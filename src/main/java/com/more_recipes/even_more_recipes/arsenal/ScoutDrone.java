package com.more_recipes.even_more_recipes.arsenal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hovers over its owner and makes hostile mobs it can see glow. */
public class ScoutDrone extends OwnedMachine {
    private static final int RANGE = 24;

    public ScoutDrone(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected Item kit() {
        return Arsenal.DRONE_ITEM.get();
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public void aiStep() {
        super.aiStep();
        setNoGravity(true);
        if (!(level() instanceof ServerLevel server))
            return;
        LivingEntity owner = getOwner();
        Vec3 want = Vec3.ZERO;
        if (!isOrderedToSit() && owner != null && owner.level() == server) {
            Vec3 back = owner.getLookAngle().multiply(1, 0, 1).normalize().scale(-1.2);
            Vec3 goal = owner.position().add(back.x, 2.6, back.z);
            if (position().distanceToSqr(goal) > 256)
                moveTo(goal.x, goal.y, goal.z, getYRot(), getXRot());
            else
                want = goal.subtract(position()).scale(0.2);
            setYRot(owner.getYRot());
            yBodyRot = getYRot();
        }
        setDeltaMovement(want.add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
        if (tickCount % 30 == 0)
            for (Mob mob : server.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(RANGE),
                    m -> m instanceof Enemy && m.isAlive() && m.distanceToSqr(this) <= RANGE * RANGE && hasLineOfSight(m)))
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ARMOR_STAND_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ARMOR_STAND_BREAK;
    }
}
