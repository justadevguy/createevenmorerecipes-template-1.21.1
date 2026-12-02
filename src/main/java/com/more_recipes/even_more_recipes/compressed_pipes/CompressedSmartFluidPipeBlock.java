package com.more_recipes.even_more_recipes.compressed_pipes;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Compressed Smart Fluid Pipe: Create's filtering pipe, for compressed pipe networks. */
public class CompressedSmartFluidPipeBlock extends SmartFluidPipeBlock implements CompressedFluidBlock {

    public static final MapCodec<CompressedSmartFluidPipeBlock> CODEC = simpleCodec(CompressedSmartFluidPipeBlock::new);

    public CompressedSmartFluidPipeBlock(Properties properties) {
        super(properties);
    }

    /** When placed, line up with neighbouring pipes, but only compressed ones. */
    @Override
    protected boolean prefersConnectionTo(LevelReader reader, BlockPos pos, Direction facing) {
        BlockPos neighbourPos = pos.relative(facing);
        return super.prefersConnectionTo(reader, pos, facing)
            && !CompressedFluidBlock.isOtherNetwork(true, reader, neighbourPos, reader.getBlockState(neighbourPos));
    }

    @Override
    public BlockEntityType<? extends SmartFluidPipeBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_SMART_FLUID_PIPE_BE.get();
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
