package com.more_recipes.even_more_recipes.ironworks.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Acid Spill Trap: low-profile hazard plate that applies acid damage and poison to entities stepping on it.
 */
public class AcidSpillTrapBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public AcidSpillTrapBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            if (level.getGameTime() % 10 == 0) {
                living.hurt(level.damageSources().magic(), 2.0f);
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            }
        }
        super.stepOn(level, pos, state, entity);
    }
}
