package com.more_recipes.even_more_recipes.infrastructure.instruments;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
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

/** A box with one input face (FACING, the face that was clicked, so it points at the player) and five output faces, each with its own sub-tank. */
public class FluidManifoldBlock extends DirectionalBlock implements IBE<FluidManifoldBlockEntity> {

    public static final MapCodec<FluidManifoldBlock> CODEC = simpleCodec(FluidManifoldBlock::new);
    private static final VoxelShape SHAPE = Block.box(1, 1, 1, 15, 15, 15);

    public FluidManifoldBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH));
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

    /** The input face points away from the block it was placed against. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<FluidManifoldBlockEntity> getBlockEntityClass() {
        return FluidManifoldBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidManifoldBlockEntity> getBlockEntityType() {
        return Instruments.FLUID_MANIFOLD_BE.get();
    }
}
