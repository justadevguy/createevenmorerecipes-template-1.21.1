package com.more_recipes.even_more_recipes.arsenal;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A shell from the Field Cannon or Field Mortar. Which shell it is decides what it does; only hostile mobs are touched. */
public class WarShell extends ThrowableItemProjectile {
    private boolean lobbed;

    public WarShell(EntityType<? extends WarShell> type, Level level) {
        super(type, level);
    }

    public WarShell(Level level, double x, double y, double z, boolean lobbed) {
        super(Arsenal.SHELL.get(), x, y, z, level);
        this.lobbed = lobbed;
    }

    /** Lobbed shells fall fast, so a high arc; cannon shells fly nearly flat. */
    public static double gravity(boolean lobbed) {
        return lobbed ? 0.06 : 0.015;
    }

    @Override
    protected double getDefaultGravity() {
        return gravity(lobbed);
    }

    @Override
    protected Item getDefaultItem() {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "blast_shell"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("lobbed", lobbed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        lobbed = tag.getBoolean("lobbed");
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return target instanceof Enemy && super.canHitEntity(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            if (tickCount > 200)
                discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server))
            return;
        burst(server, result.getLocation(), BuiltInRegistries.ITEM.getKey(getItem().getItem()).getPath());
        discard();
    }

    private void burst(ServerLevel server, Vec3 at, String kind) {
        double radius = lobbed ? 4 : 3;
        Entity owner = getOwner();
        DamageSource source = server.damageSources().explosion(this, owner);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, radius * 2, radius * 2, radius * 2),
                e -> e instanceof Enemy && e.isAlive() && e.distanceToSqr(at) <= radius * radius + 1)) {
            switch (kind) {
                case "fire_shell" -> {
                    target.hurt(source, 6);
                    target.igniteForSeconds(8);
                }
                case "flash_shell" -> {
                    target.hurt(source, 2);
                    effect(target, MobEffects.BLINDNESS, 6, 0);
                    effect(target, MobEffects.WEAKNESS, 8, 1);
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, 6, 2);
                    effect(target, MobEffects.GLOWING, 10, 0);
                }
                case "net_shell" -> {
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, 8, 6);
                    effect(target, MobEffects.WEAKNESS, 8, 0);
                    target.setDeltaMovement(Vec3.ZERO);
                }
                default -> {
                    target.hurt(source, lobbed ? 12 : 16);
                    target.knockback(0.8, at.x - target.getX(), at.z - target.getZ());
                }
            }
        }
        server.sendParticles(kind.equals("fire_shell") ? ParticleTypes.FLAME : kind.equals("flash_shell") ? ParticleTypes.END_ROD
                : kind.equals("net_shell") ? ParticleTypes.ITEM_COBWEB : ParticleTypes.EXPLOSION,
            at.x, at.y + 0.3, at.z, kind.equals("blast_shell") ? 3 : 60, radius / 2, 0.5, radius / 2, 0.02);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.6F, 1.1F);
    }

    private static void effect(LivingEntity target, Holder<MobEffect> effect, int seconds, int level) {
        target.addEffect(new MobEffectInstance(effect, seconds * 20, level));
    }
}
