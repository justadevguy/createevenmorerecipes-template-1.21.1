package com.more_recipes.even_more_recipes.steelvariants;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Electromagnet Crane: shaft in from above, magnetic stacks up from below and out on the facing side. */
public class ElectromagnetCraneBlock extends HorizontalKineticBlock implements IBE<ElectromagnetCraneBlockEntity> {

    public ElectromagnetCraneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState().setValue(HORIZONTAL_FACING,
            face.getAxis().isHorizontal() ? face.getOpposite() : context.getHorizontalDirection());
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Class<ElectromagnetCraneBlockEntity> getBlockEntityClass() {
        return ElectromagnetCraneBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectromagnetCraneBlockEntity> getBlockEntityType() {
        return Electrical.CRANE_BE.get();
    }
}
