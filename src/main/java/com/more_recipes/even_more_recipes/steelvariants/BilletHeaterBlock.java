package com.more_recipes.even_more_recipes.steelvariants;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Induction Billet Heater: placed like a Mechanical Press, two blocks above a belt or depot. */
public class BilletHeaterBlock extends HorizontalKineticBlock implements IBE<BilletHeaterBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 2, 0, 16, 16, 16);

    public BilletHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        return preferred != null ? defaultBlockState().setValue(HORIZONTAL_FACING, preferred) : super.getStateForPlacement(context);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<BilletHeaterBlockEntity> getBlockEntityClass() {
        return BilletHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BilletHeaterBlockEntity> getBlockEntityType() {
        return Electrical.BILLET_HEATER_BE.get();
    }
}
