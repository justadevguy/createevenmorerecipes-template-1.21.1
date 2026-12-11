package com.more_recipes.even_more_recipes.homestead.kinetics;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compact 1-block-wide undershot paddle wheel driven by water directly underneath.
 */
public class UndershotPaddleWheelBlock extends HorizontalKineticBlock implements IBE<UndershotPaddleWheelBlockEntity> {

    public UndershotPaddleWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean isMoving) {
        if (!level.isClientSide && neighborPos.equals(pos.below())
            && level.getBlockEntity(pos) instanceof UndershotPaddleWheelBlockEntity be) {
            be.refreshWater();
        }
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<UndershotPaddleWheelBlockEntity> getBlockEntityClass() {
        return UndershotPaddleWheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends UndershotPaddleWheelBlockEntity> getBlockEntityType() {
        return HomesteadKinetics.UNDERSHOT_PADDLE_WHEEL_BE.get();
    }
}
