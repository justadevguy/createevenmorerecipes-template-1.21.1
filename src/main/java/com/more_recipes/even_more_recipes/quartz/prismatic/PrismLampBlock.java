package com.more_recipes.even_more_recipes.quartz.prismatic;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Prism Lamp (Quartz update Q13): a redstone lamp that, while powered, steps through seven colours, one per second.
 * The colour is the blockstate {@code color} (0-6), tinted client side by {@code PrismaticClient}. The only
 * scheduled tick is the colour step and exists only while the lamp is lit: an unlit lamp does nothing. Guide:
 * quartz.md.
 */
public class PrismLampBlock extends Block {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, Prismatic.COLORS - 1);
    /** Ticks between two colours. */
    public static final int STEP_TICKS = 20;

    public PrismLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(COLOR, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, COLOR);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIT, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this) && state.getValue(LIT)) {
            level.scheduleTick(pos, this, STEP_TICKS);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
            boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        boolean lit = state.getValue(LIT);
        boolean powered = level.hasNeighborSignal(pos);
        if (lit == powered) {
            return;
        }
        level.setBlock(pos, state.setValue(LIT, powered), 2);
        if (powered) {
            level.scheduleTick(pos, this, STEP_TICKS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (!level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.setValue(LIT, false), 2);
            return;
        }
        level.setBlock(pos, state.setValue(COLOR, (state.getValue(COLOR) + 1) % Prismatic.COLORS), 2);
        level.scheduleTick(pos, this, STEP_TICKS);
    }
}
