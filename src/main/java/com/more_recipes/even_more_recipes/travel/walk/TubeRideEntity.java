package com.more_recipes.even_more_recipes.travel.walk;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.travel.launch.Launchers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * A rider in the Passenger Tube. Server and client both advance it along the same block path, so no movement packets are
 * needed. However the ride ends, the rider is set down beside a station, never left inside the glass.
 */
public class TubeRideEntity extends Entity implements IEntityWithComplexSpawn {

    private long[] path = new long[0];
    private float speed;
    private float travelled;
    private UUID rider;

    public TubeRideEntity(EntityType<? extends TubeRideEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void spawn(Level level, List<BlockPos> path, float speed, LivingEntity passenger) {
        TubeRideEntity entity = Walks.TUBE_RIDE.get().create(level);
        entity.path = path.stream().mapToLong(BlockPos::asLong).toArray();
        entity.speed = speed;
        entity.rider = passenger.getUUID();
        entity.follow();
        level.addFreshEntity(entity);
        passenger.startRiding(entity, true);
    }

    private BlockPos block(int index) {
        return BlockPos.of(path[Math.clamp(index, 0, path.length - 1)]);
    }

    private void follow() {
        int index = (int) travelled;
        Vec3 local = Vec3.atCenterOf(block(index)).lerp(Vec3.atCenterOf(block(index + 1)), travelled - index)
            .add(0, -0.4, 0);
        Vec3 pos = SableCompat.toGlobal(level(), block(0), local);
        setPos(pos.x, pos.y, pos.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (path.length < 2) {
            if (!level().isClientSide)
                discard();
            return;
        }
        travelled = Math.min(path.length - 1, travelled + speed);
        follow();
        if (level().isClientSide)
            return;
        for (Entity passenger : getPassengers())
            passenger.resetFallDistance();
        if (getPassengers().isEmpty() && tickCount > 5)
            end(travelled * 2 >= path.length - 1);
        else if (travelled >= path.length - 1)
            end(true);
        else if (!PassengerTubeBlock.joins(level().getBlockState(block((int) Math.ceil(travelled))), Direction.DOWN))
            end(false);
    }

    private void end(boolean atDestination) {
        Entity passenger = getPassengers().isEmpty() ? ((ServerLevel) level()).getEntity(rider) : getFirstPassenger();
        if (passenger != null) {
            passenger.stopRiding();
            BlockPos station = block(atDestination ? path.length - 1 : 0);
            Vec3 spot = SableCompat.toGlobal(level(), station, spotBeside(station));
            passenger.teleportTo(spot.x, spot.y, spot.z);
            passenger.setDeltaMovement(Vec3.ZERO);
            passenger.hurtMarked = true;
            passenger.resetFallDistance();
            Launchers.softLanding(passenger);
        }
        discard();
    }

    /** Two free blocks over a floor beside the station, else two free blocks anywhere beside it, else on top of it. */
    private Vec3 spotBeside(BlockPos station) {
        BlockPos fallback = null;
        for (int dy : new int[] { 0, -1, 1 })
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos pos = station.relative(side).above(dy);
                if (!free(pos) || !free(pos.above()))
                    continue;
                if (!free(pos.below()))
                    return Vec3.atBottomCenterOf(pos);
                if (fallback == null)
                    fallback = pos;
            }
        return Vec3.atBottomCenterOf(fallback != null ? fallback : station.above());
    }

    private boolean free(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return state.getCollisionShape(level(), pos).isEmpty() && state.getFluidState().isEmpty();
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
        if (rider == null)
            return;
        tag.putLongArray("Path", Arrays.copyOf(path, path.length));
        tag.putFloat("Speed", speed);
        tag.putFloat("Travelled", travelled);
        tag.putUUID("Rider", rider);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (!tag.hasUUID("Rider"))
            return;
        path = tag.getLongArray("Path");
        speed = tag.getFloat("Speed");
        travelled = tag.getFloat("Travelled");
        rider = tag.getUUID("Rider");
    }
}
