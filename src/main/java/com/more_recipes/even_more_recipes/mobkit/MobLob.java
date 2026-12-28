package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.ruins.RuinEnemy;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** What a table enemy throws: it bursts ("blast") or leaves a cloud ("cloud") after a short fuse, never breaking blocks. */
public class MobLob extends ThrowableItemProjectile {
    private static final int FUSE = 25;
    private int fuse = FUSE;
    private float power = 1.5F;
    private String effect = "";

    public MobLob(EntityType<? extends MobLob> type, Level level) {
        super(type, level);
    }

    public MobLob(LivingEntity thrower, Level level, float power, String effect) {
        super(MobKit.LOB.get(), thrower, level);
        this.power = power;
        this.effect = effect;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide)
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 0, 0.02, 0);
        else if (--fuse <= 0)
            burst();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide && !(result.getEntity() instanceof RuinEnemy))
            burst();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("power", power);
        tag.putString("effect", effect);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        power = tag.getFloat("power");
        effect = tag.getString("effect");
    }

    private void burst() {
        if (isRemoved())
            return;
        if (effect.isEmpty())
            level().explode(this, null, MobPowers.GENTLE, getX(), getY(), getZ(), power, false, Level.ExplosionInteraction.NONE);
        else
            MobPowers.cloud((ServerLevel) level(), position(), getOwner(), effect, power);
        discard();
    }
}
