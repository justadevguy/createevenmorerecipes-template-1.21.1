package com.more_recipes.even_more_recipes.travel.zip;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * A rider (on a pulley) or a parcel travelling a {@link CableRoute}. Like the rider seats, server and client both advance
 * it, so no movement packets are needed. The carried stack is the parcel itself, or a copy of the pulley to draw.
 */
public class ZiplineRideEntity extends Entity implements IEntityWithComplexSpawn {

    public static final double RIDER_DROP = 1.75;
    public static final double CARGO_DROP = 0.6;
    /** How far short of the two end anchors (and their posts) a ride starts and stops. */
    private static final double END_GAP = 0.8;
    private static final int BRAKING_DISTANCE = 6;

    private BlockPos origin = BlockPos.ZERO;
    private List<BlockPos> nodes = List.of();
    private float[] speeds;
    private boolean[] steel;
    private ItemStack carried = ItemStack.EMPTY;
    private UUID rider;
    private boolean braked;
    /** The route ends at a Cable Junction, where the rider goes on down the cable they look at. */
    private boolean junction;
    private boolean warned;
    private float travelled;
    private int checked = -1;

    public ZiplineRideEntity(EntityType<? extends ZiplineRideEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Starts a ride of {@code player} (null for a parcel) along {@code route}. */
    static void spawn(Level level, CableRoute route, ItemStack carried, Player player) {
        spawn(level, route, carried, player, false);
    }

    /** {@code continued}: the ride goes on from a junction, so it starts right at the first anchor. */
    private static void spawn(Level level, CableRoute route, ItemStack carried, Player player, boolean continued) {
        ZiplineRideEntity entity = Ziplines.RIDE.get().create(level);
        entity.origin = route.nodes().getFirst();
        entity.nodes = route.nodes();
        entity.speeds = route.speeds();
        entity.steel = route.steel();
        entity.carried = carried;
        entity.rider = player == null ? null : player.getUUID();
        entity.braked = ArrivalBrakeBlock.beside(level, route.nodes().getLast()) != null;
        entity.junction = player != null && !entity.braked
            && level.getBlockState(route.nodes().getLast()).getBlock() instanceof CableJunctionBlock;
        entity.travelled = continued ? 0 : (float) Math.min(END_GAP, entity.total() / 4);
        entity.follow();
        level.addFreshEntity(entity);
        if (player != null)
            player.startRiding(entity, true);
    }

    public ItemStack carried() {
        return carried;
    }

    public boolean hasRider() {
        return rider != null;
    }

    private double spanLength(int span) {
        return CableMath.length(nodes.get(span), nodes.get(span + 1));
    }

    private double total() {
        double total = 0;
        for (int i = 0; i < nodes.size() - 1; i++)
            total += spanLength(i);
        return total;
    }

    /** The span the ride is on. */
    private int span() {
        double left = travelled;
        for (int i = 0; i < nodes.size() - 2; i++) {
            left -= spanLength(i);
            if (left < 0)
                return i;
        }
        return nodes.size() - 2;
    }

    private Vec3 cablePoint() {
        int span = span();
        double left = travelled;
        for (int i = 0; i < span; i++)
            left -= spanLength(i);
        return CableMath.point(nodes.get(span), nodes.get(span + 1), steel[span], Math.min(1, left / spanLength(span)));
    }

    private Vec3 heading() {
        int span = span();
        return Vec3.atLowerCornerOf(nodes.get(span + 1).subtract(nodes.get(span))).normalize();
    }

    private void follow() {
        Vec3 local = cablePoint().add(0, rider == null ? -CARGO_DROP : -RIDER_DROP, 0);
        Vec3 pos = SableCompat.toGlobal(level(), origin, local);
        setPos(pos.x, pos.y, pos.z);
        Vec3 heading = heading();
        setYRot((float) Math.toDegrees(Math.atan2(-heading.x, heading.z)));
    }

    private float speed() {
        float speed = speeds[span()];
        if (braked)
            speed *= (float) Math.max(0.2, Math.min(1, (total() - END_GAP - travelled) / BRAKING_DISTANCE));
        return speed;
    }

    @Override
    public void tick() {
        super.tick();
        if (nodes.size() < 2) {
            if (!level().isClientSide)
                discard();
            return;
        }
        double end = total() - (junction ? 0 : END_GAP);
        travelled = (float) Math.min(end, travelled + speed());
        follow();
        if (level().isClientSide)
            return;
        for (Entity passenger : getPassengers())
            passenger.resetFallDistance();
        if (rider != null && getPassengers().isEmpty() && tickCount > 10) {
            end(false);
            return;
        }
        int span = span();
        if (span != checked) {
            checked = span;
            BlockPos a = nodes.get(span), b = nodes.get(span + 1);
            if (level().isLoaded(a) && !(level().getBlockEntity(a) instanceof CableAnchorBlockEntity anchor
                    && anchor.linkTo(b) != null)) {
                end(false);
                return;
            }
        }
        if (rider != null && hitsGround()) {
            end(false);
            return;
        }
        if (junction && !warned && end - travelled < 8) {
            warned = true;
            Player player = level().getPlayerByUUID(rider);
            if (player != null)
                player.displayClientMessage(Component.translatable(Ziplines.TEXT + "junction_ahead"), true);
        }
        if (travelled >= end)
            end(true);
    }

    /** Past a junction: hooks the rider onto the cable they look at, never the one they came by. */
    private boolean carryOn(Player player, BlockPos stop) {
        Vec3 look = SableCompat.toFrameOf(level(), stop, player.getEyePosition().add(player.getLookAngle()))
            .subtract(SableCompat.toFrameOf(level(), stop, player.getEyePosition()));
        CableRoute route = CableRoute.find(level(), stop, look, carried.getItem() instanceof PoweredPulleyItem, false,
            nodes.get(nodes.size() - 2));
        if (route == null)
            return false;
        player.stopRiding();
        spawn(level(), route, carried, player, true);
        discard();
        return true;
    }

    /** A solid block where the rider's body is, away from the anchors and their posts. */
    private boolean hitsGround() {
        Vec3 point = cablePoint();
        for (BlockPos node : nodes)
            if (point.distanceToSqr(Vec3.atCenterOf(node)) < 6)
                return false;
        BlockPos body = BlockPos.containing(point.add(0, -1.2, 0));
        return level().getBlockState(body).isCollisionShapeFullBlock(level(), body);
    }

    private void end(boolean arrived) {
        BlockPos stop = nodes.get(arrived ? nodes.size() - 1 : span());
        if (rider == null) {
            deliver(arrived ? stop : null);
        } else {
            Player player = level().getPlayerByUUID(rider);
            if (arrived && junction && player != null && player.getVehicle() == this && carryOn(player, stop))
                return;
            if (player != null && player.getVehicle() == this) {
                float speed = speed();
                Vec3 heading = heading();
                player.stopRiding();
                // Without a brake a fast arrival throws the rider on; otherwise they are set down safely.
                boolean thrown = arrived && !braked && speed > 0.6 && level().noCollision(player,
                    player.getDimensions(player.getPose()).makeBoundingBox(position()));
                Vec3 spot = thrown || !arrived ? position()
                    : SableCompat.toGlobal(level(), stop, dismountSpot(level(), stop));
                player.teleportTo(spot.x, spot.y, spot.z);
                if (thrown) {
                    Vec3 along = SableCompat.toGlobal(level(), stop, Vec3.atCenterOf(stop).add(heading))
                        .subtract(SableCompat.toGlobal(level(), stop, Vec3.atCenterOf(stop)));
                    player.setDeltaMovement(along.scale(speed));
                    player.hurtMarked = true;
                }
                player.resetFallDistance();
            }
            if (arrived && braked && ArrivalBrakeBlock.beside(level(), stop) != null)
                ArrivalBrakeBlock.pulse(level(), ArrivalBrakeBlock.beside(level(), stop));
        }
        discard();
    }

    private void deliver(BlockPos stop) {
        ItemStack stack = carried;
        carried = ItemStack.EMPTY;
        if (stop != null) {
            PackageRunnerBlockEntity runner = PackageRunnerBlockEntity.beside(level(), stop);
            if (runner != null)
                stack = runner.receive(stack);
        }
        if (!stack.isEmpty())
            spawnAtLocation(stack);
    }

    /** Two free blocks with a floor beside or below the anchor. */
    public static Vec3 dismountSpot(Level level, BlockPos anchor) {
        for (int dy = -1; dy >= -5; dy--)
            for (Direction dir : new Direction[] { Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST }) {
                BlockPos pos = anchor.above(dy);
                if (dir != Direction.UP)
                    pos = pos.relative(dir);
                if (free(level, pos) && free(level, pos.above()) && !free(level, pos.below()))
                    return Vec3.atBottomCenterOf(pos);
            }
        return Vec3.atCenterOf(anchor).add(0, -RIDER_DROP, 0);
    }

    private static boolean free(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return position();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {}

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        CompoundTag tag = new CompoundTag();
        addAdditionalSaveData(tag);
        buffer.writeNbt(tag);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        if (tag != null)
            readAdditionalSaveData(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (nodes.size() < 2)
            return;
        tag.put("Carried", carried.saveOptional(registryAccess()));
        tag.putLongArray("Nodes", nodes.stream().mapToLong(BlockPos::asLong).toArray());
        int[] speedBits = new int[nodes.size() - 1];
        byte[] steelBits = new byte[nodes.size() - 1];
        for (int i = 0; i < speedBits.length; i++) {
            speedBits[i] = Float.floatToIntBits(speeds[i]);
            steelBits[i] = (byte) (steel[i] ? 1 : 0);
        }
        tag.putIntArray("Speeds", speedBits);
        tag.putByteArray("Steel", steelBits);
        tag.putFloat("Travelled", travelled);
        tag.putBoolean("Braked", braked);
        tag.putBoolean("Junction", junction);
        if (rider != null)
            tag.putUUID("Rider", rider);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        long[] packed = tag.getLongArray("Nodes");
        int[] speedBits = tag.getIntArray("Speeds");
        byte[] steelBits = tag.getByteArray("Steel");
        if (packed.length < 2 || speedBits.length != packed.length - 1 || steelBits.length != packed.length - 1)
            return;
        List<BlockPos> read = new ArrayList<>(packed.length);
        for (long pos : packed)
            read.add(BlockPos.of(pos));
        speeds = new float[speedBits.length];
        steel = new boolean[speedBits.length];
        for (int i = 0; i < speedBits.length; i++) {
            speeds[i] = Float.intBitsToFloat(speedBits[i]);
            steel[i] = steelBits[i] != 0;
        }
        nodes = read;
        origin = read.getFirst();
        carried = ItemStack.parseOptional(registryAccess(), tag.getCompound("Carried"));
        travelled = tag.getFloat("Travelled");
        braked = tag.getBoolean("Braked");
        junction = tag.getBoolean("Junction");
        rider = tag.hasUUID("Rider") ? tag.getUUID("Rider") : null;
    }
}
