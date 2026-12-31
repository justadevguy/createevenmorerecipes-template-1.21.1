package com.more_recipes.even_more_recipes.fluidindustry.heat;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A dial mounted on a block (FACING points away from it) that reads its heat, as a comparator signal too. */
public class HeatMeterBlock extends DirectionalBlock implements IBE<HeatMeterBlockEntity>, IWrenchable {

    private static final VoxelShape[] SHAPES = {
        Block.box(3, 12, 3, 13, 16, 13), Block.box(3, 0, 3, 13, 4, 13), Block.box(3, 3, 12, 13, 13, 16),
        Block.box(3, 3, 0, 13, 13, 4), Block.box(12, 3, 3, 16, 13, 13), Block.box(0, 3, 3, 4, 13, 13) };

    public HeatMeterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(HeatMeterBlock::new);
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
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(HeatMeterBlockEntity::signal).orElse(0);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HeatMeterBlockEntity> getBlockEntityClass() {
        return HeatMeterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatMeterBlockEntity> getBlockEntityType() {
        return HeatLoops.HEAT_METER.type().get();
    }
}
