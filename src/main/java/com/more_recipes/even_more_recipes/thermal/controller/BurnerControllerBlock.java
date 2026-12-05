package com.more_recipes.even_more_recipes.thermal.controller;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.thermal.Thermal;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Placed beside a Blaze Burner with FACING pointing at it. It feeds the burner fuel only while the basin above the
 * burner holds a recipe that needs more heat than the burner gives (see {@link BurnerControllerBlockEntity}).
 */
public class BurnerControllerBlock extends HorizontalDirectionalBlock implements IBE<BurnerControllerBlockEntity> {

    public static final MapCodec<BurnerControllerBlock> CODEC = simpleCodec(BurnerControllerBlock::new);

    /** The box against the burner (north = z 0) plus a funnel on top for hoppers; rotated by FACING. */
    private static final VoxelShaper SHAPE = VoxelShaper.forHorizontal(
        Shapes.or(Block.box(2, 0, 0, 14, 10, 8), Block.box(4, 10, 2, 12, 13, 6)), Direction.NORTH);

    public BurnerControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    /** Faces the burner that was clicked, else any burner beside the spot, else away from the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clicked = context.getClickedFace();
        if (clicked.getAxis().isHorizontal() && isBurner(level.getBlockState(pos.relative(clicked.getOpposite()))))
            return defaultBlockState().setValue(FACING, clicked.getOpposite());
        for (Direction direction : Direction.Plane.HORIZONTAL)
            if (isBurner(level.getBlockState(pos.relative(direction))))
                return defaultBlockState().setValue(FACING, direction);
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    private static boolean isBurner(BlockState state) {
        return state.getBlock() instanceof BlazeBurnerBlock;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    /** The block entity drops its fuel in {@code destroy()}. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<BurnerControllerBlockEntity> getBlockEntityClass() {
        return BurnerControllerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BurnerControllerBlockEntity> getBlockEntityType() {
        return Thermal.BURNER_CONTROLLER_BE.get();
    }
}
