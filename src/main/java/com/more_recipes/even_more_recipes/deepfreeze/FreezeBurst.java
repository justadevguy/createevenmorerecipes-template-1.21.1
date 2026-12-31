package com.more_recipes.even_more_recipes.deepfreeze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The cold blast shared by the Cryo Grenade and the Cryo Rocket, and the single-target chill of the Cryosteel Saber: every
 * living thing in range is frozen (the vanilla powder-snow freeze, so it is slowed, tinted and takes freeze damage), put
 * out and slowed. A wearer of the full Frost Armor set and the vanilla freeze-immune mobs shrug it off. The block part
 * (only when mob griefing is on) turns water sources into Frosted Ice, which melts back by itself, and puts out fires.
 * Hand-copied numbers (grenade 5 blocks, rocket 6) are in the lang text, JEI and the guide.
 */
public final class FreezeBurst {

    /** Blocks the cold reaches into terrain (a 7x7x7 cube at most: one pass per blast, no ticking). */
    private static final int BLOCK_RADIUS = 3;

    private FreezeBurst() {}

    /** A blast around {@code pos}: damage falls off to half at the rim. */
    public static void blast(ServerLevel level, Vec3 pos, double radius, int frozenTicks, int effectTicks, float damage) {
        AABB box = new AABB(pos, pos).inflate(radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box)) {
            double dist = e.getBoundingBox().getCenter().distanceTo(pos);
            if (dist > radius)
                continue;
            chill(e, frozenTicks, effectTicks, (float) (damage * (1.0 - 0.5 * dist / radius)));
        }
        if (level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
            freezeBlocks(level, pos, Math.min(BLOCK_RADIUS, (int) radius));
        level.playSound(null, BlockPos.containing(pos), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 1.5f);
        level.playSound(null, BlockPos.containing(pos), SoundEvents.POWDER_SNOW_PLACE, SoundSource.PLAYERS, 1.4f, 0.7f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 0.4, pos.z, 90, radius * 0.35, 0.6, radius * 0.35, 0.08);
        level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 0.3, pos.z, 18, radius * 0.25, 0.3, radius * 0.25, 0.05);
    }

    /**
     * Chills one entity: ticks frozen (at least {@code frozenTicks}, 140 is fully frozen), Slowness III and Mining Fatigue II
     * for {@code effectTicks}, fire put out, and {@code damage} of freeze damage (three times that to blazes, magma cubes
     * and striders, which the vanilla tag says freezing hurts extra). Returns false when the target is immune.
     */
    public static boolean chill(LivingEntity e, int frozenTicks, int effectTicks, float damage) {
        if (isImmune(e))
            return false;
        e.clearFire();
        e.setTicksFrozen(Math.max(e.getTicksFrozen(), frozenTicks));
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectTicks, 2));
        e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, effectTicks, 1));
        if (damage > 0.0f) {
            float scaled = e.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES) ? damage * 3.0f : damage;
            e.hurt(e.level().damageSources().freeze(), scaled);
        }
        return true;
    }

    /** Freeze-immune mobs (strays, snow golems, ...) and anyone wearing the full Frost Armor set. */
    public static boolean isImmune(LivingEntity e) {
        return e.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) || FrostArmor.fullSet(e);
    }

    private static void freezeBlocks(ServerLevel level, Vec3 pos, int r) {
        BlockPos centre = BlockPos.containing(pos);
        double limit = (r + 0.5) * (r + 0.5);
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-r, -r, -r), centre.offset(r, r, r))) {
            if (p.distToCenterSqr(pos) > limit)
                continue;
            BlockState state = level.getBlockState(p);
            if (state.is(BlockTags.FIRE)) {
                level.removeBlock(p, false);
            } else if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
                BlockPos fixed = p.immutable();
                level.setBlockAndUpdate(fixed, Blocks.FROSTED_ICE.defaultBlockState());
                level.scheduleTick(fixed, Blocks.FROSTED_ICE, Mth.nextInt(level.getRandom(), 60, 120));
            }
        }
    }
}
