package com.more_recipes.even_more_recipes.travel.launch;

import java.util.UUID;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * A player or mob in flight along a {@link LaunchArc}. Like the zipline ride, server and client both advance it, so no
 * movement packets are needed.
 */
public class LaunchRideEntity extends Entity implements IEntityWithComplexSpawn {

    private BlockPos origin = BlockPos.ZERO;
    private BlockPos target = BlockPos.ZERO;
    private LaunchArc arc;
    private int duration;
    private int elapsed;
    private UUID rider;

    public LaunchRideEntity(EntityType<? extends LaunchRideEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void spawn(Level level, BlockPos origin, BlockPos target, LaunchArc arc, double speed, LivingEntity passenger) {
        LaunchRideEntity entity = Launchers.RIDE.get().create(level);
        entity.origin = origin;
        entity.target = target;
        entity.arc = arc;
        entity.duration = arc.ticks(speed);
        entity.rider = passenger.getUUID();
        entity.follow();
        level.addFreshEntity(entity);
        passenger.startRiding(entity, true);
    }

    private Vec3 local() {
        return arc.point(Math.min(1, (double) elapsed / duration));
    }

    private void follow() {
        Vec3 pos = SableCompat.toGlobal(level(), origin, local());
        setPos(pos.x, pos.y, pos.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (arc == null) {
            if (!level().isClientSide)
                discard();
            return;
        }
        elapsed++;
        follow();
        if (level().isClientSide)
            return;
        for (Entity passenger : getPassengers())
            passenger.resetFallDistance();
        if (getPassengers().isEmpty() && tickCount > 10) {
            end(false);
            return;
        }
        if (elapsed >= duration)
            end(true);
        else if (!arc.clearAt(level(), local()))
            end(false);
    }

    /** Arrived: set down on the target. Otherwise (sneaked off, or something in the way) let go here without harm. */
    private void end(boolean arrived) {
        Entity passenger = getPassengers().isEmpty()
            ? ((ServerLevel) level()).getEntity(rider)
            : getFirstPassenger();
        if (passenger != null) {
            passenger.stopRiding();
            if (arrived) {
                Vec3 spot = SableCompat.toGlobal(level(), target, arc.to());
                passenger.teleportTo(spot.x, spot.y, spot.z);
                passenger.setDeltaMovement(Vec3.ZERO);
                passenger.hurtMarked = true;
                LaunchMarkerBlock.pulse(level(), target);
            }
            passenger.resetFallDistance();
            Launchers.softLanding(passenger);
        }
        discard();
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

    private static void putVec(CompoundTag tag, String key, Vec3 v) {
        tag.putDouble(key + "X", v.x);
        tag.putDouble(key + "Y", v.y);
        tag.putDouble(key + "Z", v.z);
    }

    private static Vec3 getVec(CompoundTag tag, String key) {
        return new Vec3(tag.getDouble(key + "X"), tag.getDouble(key + "Y"), tag.getDouble(key + "Z"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (arc == null)
            return;
        tag.putLong("Origin", origin.asLong());
        tag.putLong("Target", target.asLong());
        putVec(tag, "From", arc.from());
        putVec(tag, "To", arc.to());
        tag.putDouble("Height", arc.height());
        tag.putInt("Duration", duration);
        tag.putInt("Elapsed", elapsed);
        tag.putUUID("Rider", rider);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (!tag.hasUUID("Rider"))
            return;
        origin = BlockPos.of(tag.getLong("Origin"));
        target = BlockPos.of(tag.getLong("Target"));
        arc = new LaunchArc(getVec(tag, "From"), getVec(tag, "To"), tag.getDouble("Height"));
        duration = Math.max(1, tag.getInt("Duration"));
        elapsed = tag.getInt("Elapsed");
        rider = tag.getUUID("Rider");
    }
}
