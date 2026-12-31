package com.more_recipes.even_more_recipes.travel;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.travel.station.StationAnnouncerBlock;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.more_recipes.even_more_recipes.trolley.RailPartBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * A seat hanging under the rail on a route fixed at the start. Server and client both advance it by the same speed, so
 * no movement packets are needed ({@link #lerpTo} ignores the server's). Empty seats (called ones) deliver themselves to a
 * Boarding Station; a ridden seat lets its rider off at the end and returns the item.
 */
public class RiderSeatEntity extends Entity implements IEntityWithComplexSpawn {

    /** How far below the centre of the rail the seat entity sits. */
    public static final double DROP = 1.75;

    private TubeItem path;
    private ItemStack seat = ItemStack.EMPTY;
    private UUID rider;
    private boolean borrowed;
    /** The station a borrowed seat goes back to when the ride is cut short. */
    private BlockPos home;
    /** Where the rider asked to go; null on a free ride. */
    private BlockPos goal;
    private int checked = -1;
    private boolean warned;

    public RiderSeatEntity(EntityType<? extends RiderSeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** Creates a seat at the start of {@code route} from {@code origin} and sits {@code player} (may be null) on it. */
    static RiderSeatEntity spawn(Level level, BlockPos origin, byte[] route, float speed, ItemStack seat, Player player,
            boolean borrowed) {
        RiderSeatEntity entity = Travel.SEAT_ENTITY.get().create(level);
        entity.path = new TubeItem(0, ItemStack.EMPTY, route, origin, speed, 0);
        entity.seat = seat;
        entity.borrowed = borrowed;
        entity.rider = player == null ? null : player.getUUID();
        entity.home = origin;
        entity.follow();
        level.addFreshEntity(entity);
        if (player != null)
            player.startRiding(entity, true);
        return entity;
    }

    void headFor(BlockPos destination) {
        goal = destination;
    }

    void returnTo(BlockPos station) {
        home = station;
    }

    /** A Tandem Seat also takes the nearest other player within 4 blocks, or failing that an animal on the rider's lead. */
    void takePartner(Player player) {
        if (tier().riders < 2 || player == null)
            return;
        AABB reach = player.getBoundingBox().inflate(4);
        Entity partner = level().getEntitiesOfClass(Player.class, reach,
                other -> other != player && !other.isPassenger() && !other.isSpectator()).stream()
            .min(Comparator.comparingDouble(player::distanceToSqr)).map(Entity.class::cast)
            .orElseGet(() -> level().getEntitiesOfClass(Mob.class, reach,
                    mob -> mob.getLeashHolder() == player && !mob.isPassenger()).stream()
                .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null));
        if (partner != null)
            partner.startRiding(this, true);
    }

    private SeatTier tier() {
        return seat.getItem() instanceof RiderSeatItem item ? item.tier() : SeatTier.TROLLEY;
    }

    public ItemStack seat() {
        return seat;
    }

    private Vec3 at(float distance) {
        Vec3 local = path.position(distance).add(0, -DROP, 0);
        return SableCompat.toGlobal(level(), path.origin, local);
    }

    private void follow() {
        Vec3 pos = at(path.d);
        setPos(pos.x, pos.y, pos.z);
        if (path.length() > 0) {
            Direction dir = Direction.from3DDataValue(path.route[Math.min(path.length() - 1, (int) path.d)]);
            if (dir.getAxis().isHorizontal())
                setYRot(dir.toYRot());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (path == null) {
            if (!level().isClientSide)
                discard();
            return;
        }
        path.d = Math.min(path.length(), path.d + path.speed);
        follow();
        if (level().isClientSide)
            return;
        for (Entity passenger : getPassengers())
            passenger.resetFallDistance();
        if (rider != null && tickCount > 10 && getPassengers().stream().noneMatch(e -> e.getUUID().equals(rider))) {
            end(false);
            return;
        }
        if (!warned && goal == null && rider != null && path.length() - path.d < 8 && isSwitch(path.nodePos(path.length()))) {
            warned = true;
            if (level().getPlayerByUUID(rider) instanceof ServerPlayer player)
                Rides.say(player, "switch_ahead");
        }
        int node = path.holderIndex();
        if (node != checked) {
            checked = node;
            BlockPos pos = path.nodePos(node);
            if (level().isLoaded(pos) && !(level().getBlockState(pos).getBlock() instanceof RailPartBlock<?>)) {
                end(false);
                return;
            }
        }
        if (path.d >= path.length())
            end(true);
    }

    private boolean isSwitch(BlockPos pos) {
        return level().isLoaded(pos) && level().getBlockState(pos).getBlock() instanceof RiderSwitchBlock;
    }

    /**
     * Lets everyone off and puts the seat away, or carries them on: past a Rider Switch on a free ride, or onto the next
     * line of a journey. {@code arrived}: at the end of the route.
     */
    private void end(boolean arrived) {
        BlockPos stop = path.nodePos(arrived ? path.length() : path.holderIndex());
        Player player = rider == null ? null : level().getPlayerByUUID(rider);
        boolean riding = player != null && player.getVehicle() == this;
        if (arrived && riding && player instanceof ServerPlayer server) {
            if (goal != null && !goal.equals(stop)) {
                Journeys.Leg leg = Journeys.plan(level(), stop, goal);
                if (leg != null && leg.route().length == 0)
                    stop = leg.board();
                else if (leg != null && carryOn(server, leg.board(), leg.route())) {
                    if (!leg.board().equals(stop))
                        Rides.say(server, "changing");
                    return;
                }
            } else if (goal == null && isSwitch(stop)) {
                byte[] route = RiderRoutes.follow(level(), stop, Rides.lookFrom(server, stop), path.nodePos(path.length() - 1));
                if (route.length > 0 && carryOn(server, stop, route))
                    return;
            }
        }
        if (arrived)
            StationAnnouncerBlock.ringAround(level(), stop);
        List<Entity> passengers = List.copyOf(getPassengers());
        for (Entity passenger : passengers) {
            passenger.stopRiding();
            if (arrived) {
                Vec3 spot = SableCompat.toGlobal(level(), stop, dismountSpot(stop));
                passenger.teleportTo(spot.x, spot.y, spot.z);
            }
            passenger.resetFallDistance();
        }
        BlockPos back = arrived ? stop : home;
        ItemStack stack = seat;
        seat = ItemStack.EMPTY;
        if ((borrowed || rider == null) && level().getBlockEntity(back) instanceof BoardingStationBlockEntity station)
            stack = station.add(stack);
        if (!stack.isEmpty()) {
            if (player != null && player.isAlive())
                player.getInventory().placeItemBackInInventory(stack);
            else
                spawnAtLocation(stack);
        }
        discard();
    }

    /** Swaps this seat for one on the next route, with the same riders. False when that route cannot run. */
    private boolean carryOn(ServerPlayer player, BlockPos from, byte[] route) {
        float speed = Rides.speed(level(), from, route, tier());
        if (speed <= 0)
            return false;
        List<Entity> others = getPassengers().stream().filter(e -> e != player).toList();
        ejectPassengers();
        RiderSeatEntity next = spawn(level(), from, route, speed, seat, player, borrowed);
        next.home = home;
        next.goal = goal;
        others.forEach(other -> other.startRiding(next, true));
        seat = ItemStack.EMPTY;
        discard();
        return true;
    }

    /** Somewhere to stand near the end of a ride: two free blocks with a floor, up to 4 blocks below the rail. */
    private Vec3 dismountSpot(BlockPos rail) {
        for (int dy = -1; dy >= -5; dy--)
            for (Direction dir : new Direction[] { Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST }) {
                BlockPos pos = rail.above(dy);
                if (dir != Direction.UP)
                    pos = pos.relative(dir);
                if (free(pos) && free(pos.above()) && !free(pos.below()))
                    return Vec3.atBottomCenterOf(pos);
            }
        return Vec3.atCenterOf(rail).add(0, -DROP, 0);
    }

    private boolean free(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return state.getCollisionShape(level(), pos).isEmpty() && state.getFluidState().isEmpty();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < tier().riders;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        if (tier().riders < 2) {
            super.positionRider(passenger, move);
            return;
        }
        double x = getPassengers().indexOf(passenger) == 0 ? -0.4 : 0.4;
        Vec3 offset = new Vec3(x, 0, 0).yRot((float) Math.toRadians(-getYRot()));
        move.accept(passenger, getX() + offset.x, getY(), getZ() + offset.z);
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
        if (path == null)
            return;
        tag.put("Seat", seat.saveOptional(registryAccess()));
        tag.putByteArray("Route", path.route);
        tag.putLong("Origin", path.origin.asLong());
        tag.putFloat("Speed", path.speed);
        tag.putFloat("D", path.d);
        tag.putBoolean("Borrowed", borrowed);
        tag.putLong("Home", home.asLong());
        if (goal != null)
            tag.putLong("Goal", goal.asLong());
        if (rider != null)
            tag.putUUID("Rider", rider);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (!tag.contains("Route"))
            return;
        byte[] route = tag.getByteArray("Route");
        for (byte b : route)
            if (b < 0 || b > 5)
                return;
        path = new TubeItem(0, ItemStack.EMPTY, route, BlockPos.of(tag.getLong("Origin")), tag.getFloat("Speed"), tag.getFloat("D"));
        seat = ItemStack.parseOptional(registryAccess(), tag.getCompound("Seat"));
        borrowed = tag.getBoolean("Borrowed");
        home = tag.contains("Home") ? BlockPos.of(tag.getLong("Home")) : path.origin;
        goal = tag.contains("Goal") ? BlockPos.of(tag.getLong("Goal")) : null;
        rider = tag.hasUUID("Rider") ? tag.getUUID("Rider") : null;
    }
}
