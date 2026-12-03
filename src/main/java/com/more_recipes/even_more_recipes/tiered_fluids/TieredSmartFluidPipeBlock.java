package com.more_recipes.even_more_recipes.tiered_fluids;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A tiered Smart Fluid Pipe: Create's filtering pipe, for the tier's pipe network. */
public class TieredSmartFluidPipeBlock extends SmartFluidPipeBlock implements TieredFluidBlock {

    public static final MapCodec<TieredSmartFluidPipeBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        FluidTier.CODEC.fieldOf("tier").forGetter(TieredSmartFluidPipeBlock::tier)
    ).apply(instance, TieredSmartFluidPipeBlock::new));

    private final FluidTier tier;

    public TieredSmartFluidPipeBlock(Properties properties, FluidTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    /** When placed, line up with neighbouring pipes, but only ones of this tier. */
    @Override
    protected boolean prefersConnectionTo(LevelReader reader, BlockPos pos, Direction facing) {
        BlockPos neighbourPos = pos.relative(facing);
        return super.prefersConnectionTo(reader, pos, facing)
            && !TieredFluidBlock.isOtherNetwork(tier, reader, neighbourPos, reader.getBlockState(neighbourPos));
    }

    @Override
    public BlockEntityType<? extends SmartFluidPipeBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).smartPipeBe.get();
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
