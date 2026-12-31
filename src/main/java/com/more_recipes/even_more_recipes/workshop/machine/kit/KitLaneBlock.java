package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.LaneRules;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A side lane of a {@link RowKit} row: a whole machine without a shaft, turned by the {@link KitRowBlock} beside it. */
public final class KitLaneBlock extends KitMachineBlock {

    public static final EnumProperty<Direction.Axis> ROW = KitRowBlock.ROW;
    /** Which side of the master this lane is on. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");
    private static final LaneRules LANE = new LaneRules(ROW, POSITIVE, KitRowBlock.class);

    KitLaneBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends KitMachineBlockEntity>> type,
                 WorkshopRecipeType recipes, boolean heated, boolean cooled) {
        super(properties, compressed, type, recipes, heated, cooled);
        registerDefaultState(defaultBlockState().setValue(ROW, Direction.Axis.X).setValue(POSITIVE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ROW, POSITIVE));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.lane(state, ROW, POSITIVE, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.lane(state, state.getValue(ROW), POSITIVE, mirror);
    }

    public static BlockPos masterPos(BlockState state, BlockPos pos) {
        return LANE.masterPos(state, pos);
    }

    /** 0 or 2: the lane's index in the row (the master is the middle one). */
    public static int laneIndex(BlockState state) {
        return state.getValue(POSITIVE) ? LaneBasins.LANES - 1 : 0;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (LANE.masterLost(state, pos, neighborPos, neighborState))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        LANE.removeMaster(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (!LANE.hasMaster(context.getLevel(), state, context.getClickedPos()))
            return InteractionResult.PASS;
        return RoutedMachines.wrench(context, masterPos(state, context.getClickedPos()), laneIndex(state));
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return LANE.masterStack(level, pos, state);
    }
}
