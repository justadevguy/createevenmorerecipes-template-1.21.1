package com.more_recipes.even_more_recipes.pyro.engines;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Throttle Valve: set it against any Pyro engine ({@link EngineBlockEntity}) and it limits the engine's speed and fuel use to a
 * fraction. Right-click turns the dial up (1/8 to 8/8, sneak turns it down); a redstone signal overrides the dial with signal / 15.
 * An engine with several valves around it obeys the most closed one. The valve has no block entity: the engines look at their six
 * neighbours every 10 ticks.
 */
public class ThrottleValveBlock extends Block {

    public static final int STEPS = 8;
    public static final IntegerProperty SETTING = IntegerProperty.create("setting", 1, STEPS);

    public ThrottleValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SETTING, STEPS));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(SETTING);
    }

    /** The fraction (0 to 1) this valve allows at {@code pos}: a redstone signal wins over the dial. */
    public static float fractionAt(Level level, BlockPos pos, BlockState state) {
        int signal = level.getBestNeighborSignal(pos);
        if (signal > 0)
            return signal / 15f;
        return state.getValue(SETTING) / (float) STEPS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        int setting = state.getValue(SETTING);
        setting = player.isShiftKeyDown() ? (setting <= 1 ? STEPS : setting - 1) : (setting >= STEPS ? 1 : setting + 1);
        level.setBlock(pos, state.setValue(SETTING, setting), Block.UPDATE_ALL);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.engine.valve_set", setting, STEPS), true);
        return InteractionResult.CONSUME;
    }
}
