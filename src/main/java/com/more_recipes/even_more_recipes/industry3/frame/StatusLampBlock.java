package com.more_recipes.even_more_recipes.industry3.frame;

import com.more_recipes.even_more_recipes.multiblocks.MultiblockControllerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The Status Lamp: placed against a framework or Grand Multiblock controller it shows the machine's state.
 * 0 off (idle or unformed), 1 green (running), 2 red (stalled or missing heat, structure, power or sun), 3 blue (paused
 * by redstone). It has no block entity: a scheduled tick every 10 ticks reads the adjacent controllers.
 */
public class StatusLampBlock extends Block {
    public static final IntegerProperty STATUS = IntegerProperty.create("status", 0, 3);
    private static final int POLL = 10;

    public StatusLampBlock(Properties properties) {
        super(properties.lightLevel(state -> switch (state.getValue(STATUS)) { case 0 -> 0; case 3 -> 9; default -> 12; }));
        registerDefaultState(stateDefinition.any().setValue(STATUS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATUS);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide)
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int status = 0;
        for (Direction dir : Direction.values()) {
            status = Math.max(status, statusOf(level.getBlockEntity(pos.relative(dir))));
            if (status == 2)
                break;
        }
        if (state.getValue(STATUS) != status)
            level.setBlock(pos, state.setValue(STATUS, status), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, POLL);
    }

    /** 0 off, 1 running, 2 problem, 3 paused; the highest of the adjacent controllers wins (a problem beats everything). */
    private static int statusOf(BlockEntity be) {
        if (be instanceof FrameControllerBlockEntity frame)
            return switch (frame.state()) {
                case IDLE -> 0;
                case RUNNING -> 1;
                case PAUSED -> 3;
                default -> 2;
            };
        if (be instanceof MultiblockControllerBlockEntity grand)
            return switch (grand.state()) {
                case UNFORMED, IDLE -> 0;
                case RUNNING -> 1;
                case PAUSED -> 3;
                default -> 2;
            };
        return 0;
    }
}
