package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/** A bogged whose arrows burst into a small gas cloud where they land. */
public class MireStalkerEntity extends Bogged implements RuinEnemy {
    private static final String GAS_TAG = "createevenmorerecipes:gas";

    public MireStalkerEntity(EntityType<? extends MireStalkerEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected AbstractArrow getArrow(ItemStack stack, float velocity, ItemStack weapon) {
        AbstractArrow arrow = super.getArrow(stack, velocity, weapon);
        arrow.getPersistentData().putBoolean(GAS_TAG, true);
        return arrow;
    }

    static void onArrowImpact(ProjectileImpactEvent event) {
        Projectile arrow = event.getProjectile();
        if (!(arrow.level() instanceof ServerLevel level) || !arrow.getPersistentData().getBoolean(GAS_TAG))
            return;
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof RuinEnemy)
            return;
        arrow.getPersistentData().remove(GAS_TAG);
        Vec3 pos = event.getRayTraceResult().getLocation();
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
        if (arrow.getOwner() instanceof LivingEntity owner)
            cloud.setOwner(owner);
        cloud.setRadius(2.0F);
        cloud.setDuration(80);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-0.01F);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60));
        level.addFreshEntity(cloud);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public boolean readyForShearing() {
        return false;
    }

    @Override
    protected int getHardAttackInterval() {
        return 60;
    }

    @Override
    protected int getAttackInterval() {
        return 80;
    }
}
