package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Base of the trolley rail parts. They are Pneumatic Tube parts on their own lane (lane 2, {@link #TROLLEY_LANE}): the
 * network, the flights, saving and the client drawing are all {@code millworks/pneumatic}; rail parts only join rail
 * parts (and a Drive Wheel), are 4 pixels wide and hold {@link Trolleys#MAX_TROLLEYS} trolleys in flight per line.
 */
public abstract class RailPartBlock<T extends PneumaticNodeBlockEntity> extends PneumaticBlock<T> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    protected RailPartBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int lane() {
        return TROLLEY_LANE;
    }

    /** The tier of an Overhead Rail; null for every other part (they cap neither speed nor trolleys). */
    public RailTier railTier() {
        return null;
    }

    /** A rail limits the trolleys of its line to its tier's number; other parts do not limit (the line takes the lowest value). */
    @Override
    public int maxInFlight() {
        RailTier tier = railTier();
        return tier != null ? tier.trolleys : Integer.MAX_VALUE;
    }

    @Override
    protected int armMin() {
        return 6;
    }

    /** Keeps a {@link #POWERED} property in step with redstone (for the parts that have one). */
    protected void updatePowered(BlockState state, Level level, BlockPos pos) {
        if (!state.hasProperty(POWERED))
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), 2);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide)
            updatePowered(state, level, pos);
    }
}
