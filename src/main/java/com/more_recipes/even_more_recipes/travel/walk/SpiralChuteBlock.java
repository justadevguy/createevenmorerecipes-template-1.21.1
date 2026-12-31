package com.more_recipes.even_more_recipes.travel.walk;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.serialization.MapCodec;

/** A walled slide, open on its facing side: a fast, harmless drop down a stack of them. Sneak to slow down. */
public class SpiralChuteBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<SpiralChuteBlock> CODEC = simpleCodec(SpiralChuteBlock::new);

    private static final VoxelShape NORTH_WALL = Block.box(0, 0, 0, 16, 16, 1);
    private static final VoxelShape SOUTH_WALL = Block.box(0, 0, 15, 16, 16, 16);
    private static final VoxelShape WEST_WALL = Block.box(0, 0, 0, 1, 16, 16);
    private static final VoxelShape EAST_WALL = Block.box(15, 0, 0, 16, 16, 16);

    public SpiralChuteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<SpiralChuteBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        Direction facing = below.is(this) ? below.getValue(FACING) : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction open = state.getValue(FACING);
        VoxelShape shape = Shapes.empty();
        if (open != Direction.NORTH)
            shape = Shapes.or(shape, NORTH_WALL);
        if (open != Direction.SOUTH)
            shape = Shapes.or(shape, SOUTH_WALL);
        if (open != Direction.WEST)
            shape = Shapes.or(shape, WEST_WALL);
        if (open != Direction.EAST)
            shape = Shapes.or(shape, EAST_WALL);
        return shape;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        Conveyance.limitFall(entity, entity.isShiftKeyDown() ? 0.3 : 0.9);
    }
}
