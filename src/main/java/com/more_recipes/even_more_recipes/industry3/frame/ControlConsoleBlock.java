package com.more_recipes.even_more_recipes.industry3.frame;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Control Console: placed against a controller, it reads redstone: a signal of 1 to 14 slows the machine down
 * (14 = 1/15 speed) and 15 pauses it. Like the segments it has no block entity; the controller looks for it.
 */
public class ControlConsoleBlock extends Block {

    public ControlConsoleBlock(Properties properties) {
        super(properties);
    }

    /** 0 = full speed, 15 = paused. */
    public static int signalAt(Level level, BlockPos pos) {
        return level.getBestNeighborSignal(pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (level.isClientSide)
            return;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values())
            if (level.getBlockEntity(pos.relative(dir)) instanceof FrameControllerBlockEntity controller)
                controller.requestScan();
    }
}
