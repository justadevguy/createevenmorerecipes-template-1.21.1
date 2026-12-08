package com.more_recipes.even_more_recipes.quartz.onyx;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Null Field Generator: a shaft runs through it along AXIS (drawn by Create's shaft renderer / visual). */
public class NullFieldGeneratorBlock extends RotatedPillarKineticBlock implements IBE<NullFieldGeneratorBlockEntity> {

    public NullFieldGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public Class<NullFieldGeneratorBlockEntity> getBlockEntityClass() {
        return NullFieldGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NullFieldGeneratorBlockEntity> getBlockEntityType() {
        return Onyx.NULL_FIELD_GENERATOR.type().get();
    }
}
