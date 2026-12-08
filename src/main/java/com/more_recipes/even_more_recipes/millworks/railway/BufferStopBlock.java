package com.more_recipes.even_more_recipes.millworks.railway;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The end-of-track Buffer Stop: FACING is the way the buffers point (towards the track). */
public class BufferStopBlock extends HorizontalDirectionalBlock implements IBE<BufferStopBlockEntity> {

    public static final MapCodec<BufferStopBlock> CODEC = simpleCodec(BufferStopBlock::new);
    private static final VoxelShaper SHAPE = VoxelShaper.forHorizontal(Block.box(0, 0, 3, 16, 14, 16), Direction.NORTH);

    public BufferStopBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    public Class<BufferStopBlockEntity> getBlockEntityClass() {
        return BufferStopBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BufferStopBlockEntity> getBlockEntityType() {
        return RailWorks.BUFFER_STOP_BE.get();
    }
}
