package com.more_recipes.even_more_recipes.compressed_pipes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Compressed Fluid Valve: Create's rotation-controlled valve, for compressed pipe networks. */
public class CompressedFluidValveBlock extends FluidValveBlock implements CompressedFluidBlock {

    public CompressedFluidValveBlock(Properties properties) {
        super(properties);
    }

    /** When placed, line the pipe ends up with neighbouring pipes, but only compressed ones. */
    @Override
    protected boolean prefersConnectionTo(LevelReader reader, BlockPos pos, Direction facing, boolean shaftAxis) {
        boolean prefers = super.prefersConnectionTo(reader, pos, facing, shaftAxis);
        if (!prefers || shaftAxis)
            return prefers;
        BlockPos neighbourPos = pos.relative(facing);
        return !CompressedFluidBlock.isOtherNetwork(true, reader, neighbourPos, reader.getBlockState(neighbourPos));
    }

    @Override
    public BlockEntityType<? extends FluidValveBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_FLUID_VALVE_BE.get();
    }
}
