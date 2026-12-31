package com.more_recipes.even_more_recipes.steelvariants;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Stainless kitchen blocks. FACING is the front (counter, shelving: toward the player who placed it) or, for the
 * conveyor cover, the direction of the belt it covers. The cover's shape is what stops hands reaching the belt below.
 */
public class KitchenBlock extends HorizontalDirectionalBlock {

    public enum Kind { COUNTER, SHELVING, COVER }

    private final Kind kind;

    public KitchenBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new KitchenBlock(p, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, kind == Kind.COVER ? look : look.getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (kind) {
            case COUNTER -> Shapes.block();
            // The rack stands against the side opposite its front.
            case SHELVING -> switch (facing) {
                case SOUTH -> Block.box(0, 0, 0, 16, 16, 8);
                case WEST -> Block.box(8, 0, 0, 16, 16, 16);
                case EAST -> Block.box(0, 0, 0, 8, 16, 16);
                default -> Block.box(0, 0, 8, 16, 16, 16);
            };
            case COVER -> facing.getAxis() == Direction.Axis.Z
                ? Shapes.or(Block.box(0, 0, 0, 1, 10, 16), Block.box(15, 0, 0, 16, 10, 16), Block.box(0, 10, 0, 16, 12, 16))
                : Shapes.or(Block.box(0, 0, 0, 16, 10, 1), Block.box(0, 0, 15, 16, 10, 16), Block.box(0, 10, 0, 16, 12, 16));
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
