package com.more_recipes.even_more_recipes.pyro.charring;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Soul Brazier: an iron bowl of soul fire that never goes out (no fuel, no state). Create's haunting check accepts any block of its
 * catalyst tag that has no lit property, so the brazier is in {@code create:fan_processing_catalysts/haunting}: a fan blowing through it
 * hauntes items. Standing in the flames hurts like a soul campfire (2 damage).
 */
public class SoulBrazierBlock extends Block {

    public static final int LIGHT = 10;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 10, 15);

    public SoulBrazierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity && !entity.fireImmune() && entity.getY() < pos.getY() + 0.8
            && level.getGameTime() % 10 == 0)
            entity.hurt(level.damageSources().inFire(), 2f);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.7,
                pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.02, 0);
        if (random.nextInt(12) == 0)
            level.addParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 0, 0.03, 0);
    }
}
