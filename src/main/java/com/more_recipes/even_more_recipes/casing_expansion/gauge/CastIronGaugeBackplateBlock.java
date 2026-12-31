package com.more_recipes.even_more_recipes.casing_expansion.gauge;

import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Heavy mounting frame placed behind a Create Factory Gauge. Signals gauges attached to its faces to double their
 * promised-item grace timeout so slow Blast Furnace / Cupola batches don't trigger duplicate orders.
 */
public class CastIronGaugeBackplateBlock extends Block {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public CastIronGaugeBackplateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    /** True when any adjacent block is a Cast Iron Buffer Gauge Mount. */
    public static boolean isAdjacentTo(Level level, BlockPos pos) {
        for (Direction dir : Direction.values())
            if (level.getBlockState(pos.relative(dir)).getBlock() instanceof CastIronGaugeBackplateBlock)
                return true;
        return false;
    }
}
