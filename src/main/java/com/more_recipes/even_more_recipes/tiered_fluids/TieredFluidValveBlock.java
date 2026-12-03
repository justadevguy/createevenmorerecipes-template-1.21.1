package com.more_recipes.even_more_recipes.tiered_fluids;

import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A tiered Fluid Valve: Create's rotation-controlled valve, for the tier's pipe network. */
public class TieredFluidValveBlock extends FluidValveBlock implements TieredFluidBlock {

    private final FluidTier tier;

    public TieredFluidValveBlock(Properties properties, FluidTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    /** When placed, line the pipe ends up with neighbouring pipes, but only ones of this tier. */
    @Override
    protected boolean prefersConnectionTo(LevelReader reader, BlockPos pos, Direction facing, boolean shaftAxis) {
        boolean prefers = super.prefersConnectionTo(reader, pos, facing, shaftAxis);
        if (!prefers || shaftAxis)
            return prefers;
        BlockPos neighbourPos = pos.relative(facing);
        return !TieredFluidBlock.isOtherNetwork(tier, reader, neighbourPos, reader.getBlockState(neighbourPos));
    }

    @Override
    public BlockEntityType<? extends FluidValveBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).valveBe.get();
    }
}
