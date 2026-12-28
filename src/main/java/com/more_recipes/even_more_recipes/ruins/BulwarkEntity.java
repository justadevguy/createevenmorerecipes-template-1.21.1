package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A vindicator behind a tower shield: hits from the front bounce off. It turns slowly, so it can be flanked; it also opens its
 * guard for a moment after each swing, and an axe knocks the shield down for 5 seconds.
 */
public class BulwarkEntity extends Vindicator implements RuinEnemy, ShieldBearer {
    private static final EntityDataAccessor<Boolean> SHIELD_DOWN =
        SynchedEntityData.defineId(BulwarkEntity.class, EntityDataSerializers.BOOLEAN);
    private static final float TURN_PER_TICK = 5.0F;
    private static final double BLOCK_DOT = 0.25;
    private int downTicks;

    public BulwarkEntity(EntityType<? extends BulwarkEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELD_DOWN, false);
    }

    public boolean isShieldDown() {
        return entityData.get(SHIELD_DOWN);
    }

    private void lowerShield(int ticks) {
        downTicks = Math.max(downTicks, ticks);
        entityData.set(SHIELD_DOWN, true);
    }

    @Override
    public void tick() {
        float before = yBodyRot;
        super.tick();
        yBodyRot = before + Mth.clamp(Mth.wrapDegrees(yBodyRot - before), -TURN_PER_TICK, TURN_PER_TICK);
        if (!level().isClientSide && downTicks > 0 && --downTicks == 0)
            entityData.set(SHIELD_DOWN, false);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        lowerShield(20);
        return super.doHurtTarget(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Vec3 from = source.getSourcePosition();
        if (!level().isClientSide && !isShieldDown() && from != null && !source.is(DamageTypeTags.BYPASSES_SHIELD)) {
            Vec3 toSource = from.subtract(position()).multiply(1, 0, 1).normalize();
            if (Vec3.directionFromRotation(0, yBodyRot).dot(toSource) > BLOCK_DOT) {
                if (source.getDirectEntity() instanceof LivingEntity attacker && attacker.getMainHandItem().is(ItemTags.AXES)) {
                    lowerShield(100);
                    playSound(SoundEvents.SHIELD_BREAK, 1.0F, 1.0F);
                } else {
                    playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F);
                }
                if (source.getEntity() instanceof LivingEntity attacker && getTarget() == null)
                    setTarget(attacker);
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canJoinRaid() {
        return false;
    }
}
