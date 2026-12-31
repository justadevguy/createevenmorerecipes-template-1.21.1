package com.more_recipes.even_more_recipes.industry2.heat;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * Heat Pipe: carries a Heat Exchanger's heat up. It copies the {@link BlazeBurnerBlock#HEAT_LEVEL} of the block below
 * (an exchanger or another conduit) on the next tick, so a machine on top of a pipe stack sees the same heat as on top
 * of the exchanger. The exchanger follows a chain of pipes and manifolds ({@link #next}) to find the machine it serves.
 * Cheap: no block entity, one scheduled tick per change.
 */
public class HeatPipeBlock extends Block {

    public static final int MAX_CHAIN = 32;

    public HeatPipeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlazeBurnerBlock.HEAT_LEVEL);
    }

    /** Where this conduit takes its heat from. */
    public BlockPos sourcePos(BlockState state, BlockPos pos) {
        return pos.below();
    }

    /** True if {@code state} (at the position {@code to}) takes its heat from {@code from}. */
    public static boolean feeds(Level level, BlockPos from, BlockPos to) {
        BlockState target = level.getBlockState(to);
        return target.getBlock() instanceof HeatPipeBlock pipe && pipe.sourcePos(target, to).equals(from);
    }

    /** The conduit that continues the chain from {@code pos}: the one above, else a side manifold facing away; null at the end. */
    public static BlockPos next(Level level, BlockPos pos) {
        BlockPos up = pos.above();
        if (feeds(level, pos, up))
            return up;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(d);
            if (feeds(level, pos, side))
                return side;
        }
        return null;
    }

    private static HeatLevel heatAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof HeatExchangerBlock || state.getBlock() instanceof HeatPipeBlock
            || state.getBlock() instanceof com.more_recipes.even_more_recipes.fluids3.power.HeatPumpBlock
            ? state.getValue(BlazeBurnerBlock.HEAT_LEVEL) : HeatLevel.NONE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!level.isClientSide)
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (!level.isClientSide && from.equals(sourcePos(state, pos)))
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        HeatLevel heat = heatAt(level, sourcePos(state, pos));
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != heat)
            level.setBlock(pos, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }
}
