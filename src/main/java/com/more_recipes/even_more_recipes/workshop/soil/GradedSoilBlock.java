package com.more_recipes.even_more_recipes.workshop.soil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Graded soil, used as dirt (under farmland for field crops): each random tick it has a chance to give the plant growing
 * over it one more growth tick of its own.
 */
public class GradedSoilBlock extends Block {

    private final float chance;

    public GradedSoilBlock(Properties properties, float chance) {
        super(properties);
        this.chance = chance;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() >= chance)
            return;
        BlockPos at = pos.above();
        if (level.getBlockState(at).is(Blocks.FARMLAND))
            at = at.above();
        BlockState plant = level.getBlockState(at);
        if (plant.getBlock() instanceof BonemealableBlock && plant.isRandomlyTicking())
            plant.randomTick(level, at, random);
    }
}
