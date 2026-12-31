package com.more_recipes.even_more_recipes.oilworks.units;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import com.more_recipes.even_more_recipes.parallel.LaneRules;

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

/**
 * A side lane of a {@link ChemRowBlock}: a whole machine (own tanks, catalyst and items, heated by its own burner
 * below) that takes no shaft of its own and turns at its master's speed. No item, no loot (its contents drop when it
 * goes); breaking it breaks the master, and it disappears if its master goes.
 */
public class ChemRowLaneBlock extends ChemKineticBlock<ChemRowBlockEntity> {

    public static final EnumProperty<Direction.Axis> ROW = ChemRowBlock.ROW;
    /** True when this lane is on the positive side of its master along {@link #ROW}. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");
    private static final LaneRules LANE = new LaneRules(ROW, POSITIVE, ChemRowBlock.class);

    private final Supplier<? extends BlockEntityType<? extends ChemRowBlockEntity>> type;

    public ChemRowLaneBlock(Properties properties, Supplier<? extends BlockEntityType<? extends ChemRowBlockEntity>> type) {
        super(properties, ChemRowBlockEntity.class, type::get);
        this.type = type;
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

    /** The lane's index into the master's routes (0, 1 = the master, 2). */
    public static int laneIndex(BlockState state) {
        return state.getValue(POSITIVE) ? LaneBasins.LANES - 1 : 0;
    }

    /** No shaft: the master's turns the lane. */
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

    /** Routed tier: this lane's route screen. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (!LANE.hasMaster(context.getLevel(), state, context.getClickedPos()))
            return InteractionResult.PASS;
        return RoutedMachines.wrench(context, masterPos(state, context.getClickedPos()), laneIndex(state));
    }

    /** Picking up a lane alone would leave half a machine. */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return LANE.masterStack(level, pos, state);
    }

    @Override
    public BlockEntityType<? extends ChemRowBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
