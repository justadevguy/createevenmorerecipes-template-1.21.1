package com.more_recipes.even_more_recipes.fluids.tier;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Parallel / Routed row of the Dip Tank or the Fermentation Vat: this block is the master in the middle, a
 * lane block ({@link Lane}) stands on each side of it along the row axis (the axis across {@code facing}). Every
 * block is a whole machine with its own slots and cycle; the fluid tanks are the master's. Break-together, no wrench
 * rotation; on the Routed tier a wrench click opens the route of the lane it hits.
 */
public class FluidRowBlock<T extends BlockEntity & RowMachine> extends Block implements IBE<T>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** True on the lane at the positive side of its master along the row axis. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

    public final ParallelTier tier;
    private final Class<T> beClass;
    private final Supplier<? extends BlockEntityType<? extends T>> beType;
    private final Supplier<? extends Block> lane;
    private final VoxelShape shape;

    public FluidRowBlock(Properties properties, ParallelTier tier, Class<T> beClass,
                         Supplier<? extends BlockEntityType<? extends T>> beType, Supplier<? extends Block> lane,
                         VoxelShape shape) {
        super(properties);
        this.tier = tier;
        this.beClass = beClass;
        this.beType = beType;
        this.lane = lane;
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static Direction.Axis rowAxis(BlockState state) {
        return state.getValue(FACING).getClockWise().getAxis();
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
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        Direction.Axis row = rowAxis(state);
        for (int side : new int[] {-1, 1})
            if (!context.getLevel().getBlockState(context.getClickedPos().relative(row, side)).canBeReplaced())
                return null;
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide || oldState.is(this))
            return;
        Direction.Axis row = rowAxis(state);
        for (int side : new int[] {-1, 1})
            level.setBlock(pos.relative(row, side), lane.get().defaultBlockState()
                .setValue(FACING, state.getValue(FACING)).setValue(POSITIVE, side > 0), 3);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Direction.Axis row = rowAxis(state);
            for (int side : new int[] {-1, 1}) {
                BlockPos part = pos.relative(row, side);
                BlockState partState = level.getBlockState(part);
                if (partState.is(lane.get()) && Lane.masterPos(partState, part).equals(pos))
                    level.removeBlock(part, false);
            }
        }
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        return getBlockEntityOptional(level, pos).map(be -> be.useItem(stack, player, hand, hit))
            .orElse(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        return getBlockEntityOptional(level, pos).map(be -> be.useEmpty(player)).orElse(InteractionResult.PASS);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(RowMachine::comparator).orElse(0);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** Turning it with a wrench would leave the side lanes behind. */
    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tier.routed())
            return RoutedMachines.wrench(context, context.getClickedPos(), LaneBasins.MIDDLE);
        return InteractionResult.PASS;
    }

    @Override
    public Class<T> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends T> getBlockEntityType() {
        return beType.get();
    }

    /** A side machine of a {@link FluidRowBlock}: no item, no drops of its own; breaking it breaks the master. */
    public static class Lane<T extends BlockEntity & RowMachine> extends FluidRowBlock<T> {

        public Lane(Properties properties, ParallelTier tier, Class<T> beClass,
                    Supplier<? extends BlockEntityType<? extends T>> beType, VoxelShape shape) {
            super(properties, tier, beClass, beType, () -> Blocks.AIR, shape);
            registerDefaultState(defaultBlockState().setValue(POSITIVE, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder.add(POSITIVE));
        }

        /** The row runs across the facing, so the side of the row turns with it. */
        @Override
        public BlockState rotate(BlockState state, Rotation rotation) {
            Direction side = rotation.rotate(Rotations.side(rowAxis(state), state.getValue(POSITIVE)));
            return super.rotate(state, rotation).setValue(POSITIVE, Rotations.isPositive(side));
        }

        @Override
        public BlockState mirror(BlockState state, Mirror mirror) {
            return Rotations.lane(super.mirror(state, mirror), rowAxis(state), POSITIVE, mirror);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return null;
        }

        @Override
        public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {}

        public static BlockPos masterPos(BlockState state, BlockPos pos) {
            return pos.relative(rowAxis(state), state.getValue(POSITIVE) ? -1 : 1);
        }

        /** The lane's index into the master's routes (0, or 2). */
        public static int laneIndex(BlockState state) {
            return state.getValue(POSITIVE) ? LaneBasins.LANES - 1 : 0;
        }

        private static boolean hasMaster(LevelReader level, BlockState state, BlockPos pos) {
            BlockState master = level.getBlockState(masterPos(state, pos));
            return master.getBlock() instanceof FluidRowBlock<?> && !(master.getBlock() instanceof Lane<?>);
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                         BlockPos pos, BlockPos neighborPos) {
            if (neighborPos.equals(masterPos(state, pos))
                && !(neighborState.getBlock() instanceof FluidRowBlock<?> && !(neighborState.getBlock() instanceof Lane<?>)))
                return Blocks.AIR.defaultBlockState();
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide && hasMaster(level, state, pos)) {
                BlockPos master = masterPos(state, pos);
                if (player.isCreative())
                    level.removeBlock(master, false);
                else
                    level.destroyBlock(master, true, player);
            }
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
            IBE.onRemove(state, level, pos, newState);
        }

        @Override
        public InteractionResult onWrenched(BlockState state, UseOnContext context) {
            if (!hasMaster(context.getLevel(), state, context.getClickedPos()))
                return InteractionResult.PASS;
            return RoutedMachines.wrench(context, masterPos(state, context.getClickedPos()), laneIndex(state));
        }

        @Override
        public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
            return InteractionResult.PASS;
        }

        @Override
        public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return new ItemStack(level.getBlockState(masterPos(state, pos)).getBlock());
        }
    }
}
