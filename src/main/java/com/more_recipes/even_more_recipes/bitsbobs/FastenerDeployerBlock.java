package com.more_recipes.even_more_recipes.bitsbobs;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Fastener Deployer: a contraption actor (no power, no block entity). Carried on an assembled contraption, it glues the
 * block its nozzle sweeps past to the block behind that one (the nozzle faces SIDEWAYS at a wall beside the track, out of
 * the face it was placed on), paying with the nails, rivets and bolts in the contraption's storage; see
 * {@link FastenerDeployerMovement}.
 */
public class FastenerDeployerBlock extends DirectionalBlock {

    public static final MapCodec<FastenerDeployerBlock> CODEC = simpleCodec(FastenerDeployerBlock::new);

    public FastenerDeployerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
                                  CollisionContext context) {
        return Block.box(0, 0, 0, 16, 16, 16);
    }
}
