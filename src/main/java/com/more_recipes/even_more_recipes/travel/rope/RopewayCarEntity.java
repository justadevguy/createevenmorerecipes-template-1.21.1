package com.more_recipes.even_more_recipes.travel.rope;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.travel.zip.ZiplineRideEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/**
 * A ropeway car with somebody in it, from the tower they boarded at to the end of that direction. Server and client both
 * advance it; only the cable speed is synced, taken from the Drive Station while that is loaded.
 */
public class RopewayCarEntity extends Entity implements IEntityWithComplexSpawn {

    /** How far the car's riders sit below the cable. */
    public static final double DROP = 1.75;

    private static final EntityDataAccessor<Float> SPEED =
        SynchedEntityData.defineId(RopewayCarEntity.class, EntityDataSerializers.FLOAT);

    private RopeLine line;
    private CarrierTier tier = CarrierTier.CHAIRLIFT;
    private BlockPos station = BlockPos.ZERO;
    private int car;
    private double travelled;
    private double end;

    public RopewayCarEntity(EntityType<? extends RopewayCarEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static RopewayCarEntity spawn(Level level, RopewayDriveBlockEntity station, int car, RopeLine line, CarrierTier tier,
            double start, double end, float speed) {
        RopewayCarEntity entity = Ropeways.CAR.get().create(level);
        entity.line = line;
        entity.tier = tier;
        entity.station = station.getBlockPos();
        entity.car = car;
        entity.travelled = start;
        entity.end = start < end ? end : end + line.loop();
        entity.entityData.set(SPEED, speed);
        entity.follow();
        level.addFreshEntity(entity);
        return entity;
    }

    public CarrierTier tier() {
        return tier;
    }

    private void follow() {
        BlockPos origin = line.nodes().getFirst();
        Vec3 pos = SableCompat.toGlobal(level(), origin, line.point(travelled).add(0, -DROP, 0));
        setPos(pos.x, pos.y, pos.z);
        Vec3 heading = line.heading(travelled);
        setYRot((float) Math.toDegrees(Math.atan2(-heading.x, heading.z)));
    }

    @Override
    public void tick() {
        super.tick();
        if (line == null) {
            if (!level().isClientSide)
                discard();
            return;
        }
        // Just short of the end, where the loop would already count as the way back.
        travelled = Math.min(end - 0.01, travelled + entityData.get(SPEED));
        follow();
        if (level().isClientSide)
            return;
        for (Entity passenger : getPassengers())
            passenger.resetFallDistance();
        if (level().isLoaded(station) && level().getBlockEntity(station) instanceof RopewayDriveBlockEntity drive)
            entityData.set(SPEED, drive.cableSpeed());
        if (getPassengers().isEmpty() && tickCount > 10 || !line.intact(level(), travelled))
            finish(null);
        else if (travelled >= end - 0.02)
            finish(line.nodeAt(end));
    }

    /** Sets everyone down, beside {@code tower} when the car arrived, where they are otherwise. */
    private void finish(BlockPos tower) {
        for (Entity passenger : java.util.List.copyOf(getPassengers())) {
            passenger.stopRiding();
            Vec3 spot = tower == null ? position()
                : SableCompat.toGlobal(level(), tower, ZiplineRideEntity.dismountSpot(level(), tower));
            passenger.teleportTo(spot.x, spot.y, spot.z);
            passenger.resetFallDistance();
        }
        if (level().isLoaded(station) && level().getBlockEntity(station) instanceof RopewayDriveBlockEntity drive)
            drive.release(car, getUUID());
        discard();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < tier.seats;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        int index = getPassengers().indexOf(passenger);
        double x = 0, z = 0;
        if (tier.seats > 1) {
            x = index % 2 == 0 ? -0.35 : 0.35;
            z = index / 2 == 0 ? 0.35 : -0.35;
        }
        Vec3 offset = new Vec3(x, 0, z).yRot((float) Math.toRadians(-getYRot()));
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SPEED, 0f);
    }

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
        if (line == null)
            return;
        line.write(tag);
        tag.putString("TierId", tier.id);
        tag.putLong("Station", station.asLong());
        tag.putInt("Car", car);
        tag.putDouble("Travelled", travelled);
        tag.putDouble("End", end);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        line = RopeLine.read(tag);
        tier = CarrierTier.read(tag);
        station = BlockPos.of(tag.getLong("Station"));
        car = tag.getInt("Car");
        travelled = tag.getDouble("Travelled");
        end = tag.getDouble("End");
    }
}
