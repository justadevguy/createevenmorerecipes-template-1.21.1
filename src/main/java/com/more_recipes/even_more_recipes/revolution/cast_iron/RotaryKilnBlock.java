package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cast Iron-tier Rotary Kiln controller: continuous inclined tube furnace for bulk smelting/blasting/calcining.
 * Up to 2 Rotary Kiln Drum blocks in front of it boost throughput.
 */
public class RotaryKilnBlock extends ManualMachineBlock<RotaryKilnBlockEntity> {

    public RotaryKilnBlock(Properties properties) {
        super(properties, RotaryKilnBlockEntity.class, () -> CastIronMachines.ROTARY_KILN.type().get());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, RotaryKilnBlockEntity::requestScan);
        }
    }
}
