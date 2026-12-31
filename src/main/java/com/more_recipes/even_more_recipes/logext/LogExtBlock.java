package com.more_recipes.even_more_recipes.logext;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Logistics Extension: a thin plate bolted onto a vault, Stock Link or Factory Gauge. {@link #FACING} points at the
 * host (like the machine extensions), so the plate lies on that face. No shaft, no stress: what it does is the block
 * entity's business ({@link LogExtBlockEntity}). It finds its host when it is placed, on a neighbour update and every
 * second; it stays where it is if the host goes away and works again when a host is back.
 */
public class LogExtBlock extends Block implements IBE<LogExtBlockEntity> {

    public static final DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    /** The plate for a host to the north: the whole face of the host, 3 deep. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 16, 3), Direction.NORTH);

    private final LogExtKind kind;
    private final Supplier<? extends BlockEntityType<? extends LogExtBlockEntity>> type;

    public LogExtBlock(Properties properties, LogExtKind kind,
                       Supplier<? extends BlockEntityType<? extends LogExtBlockEntity>> type) {
        super(properties);
        this.kind = kind;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN));
    }

    public LogExtKind kind() {
        return kind;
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
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        // Prefer the block that was clicked, then any other host touching this spot.
        Direction towardsClicked = context.getClickedFace().getOpposite();
        if (kind.hasHost(level, pos, towardsClicked))
            return defaultBlockState().setValue(FACING, towardsClicked);
        for (Direction direction : Direction.values())
            if (kind.hasHost(level, pos, direction))
                return defaultBlockState().setValue(FACING, direction);
        return defaultBlockState().setValue(FACING, towardsClicked);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LogExtBlockEntity extension) {
            extension.refreshHost();
            extension.onNeighborChanged();
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof LogExtBlockEntity extension ? extension.comparatorSignal() : 0;
    }

    @Override
    public Class<LogExtBlockEntity> getBlockEntityClass() {
        return LogExtBlockEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends LogExtBlockEntity> getBlockEntityType() {
        return type.get();
    }

    public static @Nullable LogExtBlockEntity at(LevelReader level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof LogExtBlockEntity extension ? extension : null;
    }
}
