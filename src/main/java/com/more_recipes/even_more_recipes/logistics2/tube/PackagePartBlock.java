package com.more_recipes.even_more_recipes.logistics2.tube;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Base of the Logistics II package tube parts. They are Millworks Pneumatic Tube parts on their own lane (lane 1): the
 * network, the flights, saving and the client drawing are all {@code millworks/pneumatic}; package parts only connect
 * to package parts (and Air Compressors), are 8 pixels wide and hold {@value PackageTubes#MAX_IN_FLIGHT} packages in
 * flight per network.
 */
public abstract class PackagePartBlock<T extends PneumaticNodeBlockEntity> extends PneumaticBlock<T> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    protected PackagePartBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int lane() {
        return 1;
    }

    @Override
    public int maxInFlight() {
        return PackageTubes.MAX_IN_FLIGHT;
    }

    @Override
    protected int armMin() {
        return 4;
    }

    /**
     * Keeps a {@link #POWERED} property in step with redstone (for the parts that have one); the network is rebuilt
     * when next needed, so routes see the change.
     */
    protected void updatePowered(BlockState state, Level level, BlockPos pos) {
        if (!state.hasProperty(POWERED))
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), 2);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block,
                                   BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide)
            updatePowered(state, level, pos);
    }
}
