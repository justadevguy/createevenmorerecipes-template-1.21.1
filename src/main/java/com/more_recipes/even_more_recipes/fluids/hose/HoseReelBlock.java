package com.more_recipes.even_more_recipes.fluids.hose;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Hose Reel: a drum that attaches to the fluid handler it faces ({@link #FACING} points at that block). A Hose
 * item links two reels; a wrench turns a reel's direction between OUT and IN; shift-click with empty hands unlinks.
 */
public class HoseReelBlock extends Block implements IBE<HoseReelBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    private static final VoxelShape[] SHAPES = new VoxelShape[6];

    static {
        // Built for a reel facing north (plate at z 0), then turned.
        for (Direction dir : Direction.values())
            SHAPES[dir.ordinal()] = shapeFor(dir);
    }

    private static VoxelShape shapeFor(Direction dir) {
        double lo = 0, hi = 10; // depth along the facing axis, measured from the attached face
        double a = 2, b = 14;
        return switch (dir) {
            case NORTH -> Shapes.box(a / 16, a / 16, lo / 16, b / 16, b / 16, hi / 16);
            case SOUTH -> Shapes.box(a / 16, a / 16, (16 - hi) / 16, b / 16, b / 16, (16 - lo) / 16);
            case WEST -> Shapes.box(lo / 16, a / 16, a / 16, hi / 16, b / 16, b / 16);
            case EAST -> Shapes.box((16 - hi) / 16, a / 16, a / 16, (16 - lo) / 16, b / 16, b / 16);
            case DOWN -> Shapes.box(a / 16, lo / 16, a / 16, b / 16, hi / 16, b / 16);
            case UP -> Shapes.box(a / 16, (16 - hi) / 16, a / 16, b / 16, (16 - lo) / 16, b / 16);
        };
    }

    public HoseReelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Faces the block that was clicked (the reel sits on its face). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).ordinal()];
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    /** The wrench flips the reel between OUT (pushes fluid into the hose) and IN. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            withBlockEntityDo(level, context.getClickedPos(), HoseReelBlockEntity::toggleDirection);
            if (context.getPlayer() != null)
                withBlockEntityDo(level, context.getClickedPos(), reel -> context.getPlayer().displayClientMessage(
                    Component.translatable(reel.isOut() ? "createevenmorerecipes.hose_reel.set_out"
                        : "createevenmorerecipes.hose_reel.set_in"), true));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Sneaking with an empty hand takes the hose off. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, reel -> reel.unlink(true));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HoseReelBlockEntity> getBlockEntityClass() {
        return HoseReelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HoseReelBlockEntity> getBlockEntityType() {
        return Hoses.REEL_TYPE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
