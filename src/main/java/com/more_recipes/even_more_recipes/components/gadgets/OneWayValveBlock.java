package com.more_recipes.even_more_recipes.components.gadgets;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The One-Way Valve: a short fluid block with an input on the back and an output on the front ({@code FACING} = where the fluid
 * leaves; placed pointing away from the player). It takes fluid in from the back only and offers it to the front only, so a
 * tank or pipe behind it can never be refilled from the front (a check valve). No pipe connections of its own: it sits between
 * two tanks, or between a tank and a pipe end, like the Fluid Manifold.
 */
public class OneWayValveBlock extends DirectionalBlock implements IBE<OneWayValveBlockEntity> {

    public static final MapCodec<OneWayValveBlock> CODEC = simpleCodec(OneWayValveBlock::new);
    private static final VoxelShape[] SHAPES = new VoxelShape[6];

    static {
        for (Direction d : Direction.values()) {
            VoxelShape shape = switch (d.getAxis()) {
                case X -> Block.box(0, 4, 4, 16, 12, 12);
                case Y -> Block.box(4, 0, 4, 12, 16, 12);
                case Z -> Block.box(4, 4, 0, 12, 12, 16);
            };
            SHAPES[d.ordinal()] = shape;
        }
    }

    public OneWayValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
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
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).ordinal()];
    }

    @Override
    public Class<OneWayValveBlockEntity> getBlockEntityClass() {
        return OneWayValveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OneWayValveBlockEntity> getBlockEntityType() {
        return ComponentGadgets.ONE_WAY_VALVE_BE.get();
    }
}
