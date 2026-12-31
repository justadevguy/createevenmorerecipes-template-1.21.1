package com.more_recipes.even_more_recipes.trades.fibre;

import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The Safety Net: a low net of rope that takes {@link #FALL_DAMAGE_FACTOR} of the fall damage (a hay bale's 20%). */
public class SafetyNetBlock extends ShapedBlock {

    public static final float FALL_DAMAGE_FACTOR = 0.2f;

    public SafetyNetBlock(Properties properties) {
        super(properties, Block.box(0, 0, 0, 16, 6, 16));
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, FALL_DAMAGE_FACTOR, level.damageSources().fall());
    }
}
