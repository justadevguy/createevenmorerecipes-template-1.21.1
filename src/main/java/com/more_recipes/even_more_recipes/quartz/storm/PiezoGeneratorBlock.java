package com.more_recipes.even_more_recipes.quartz.storm;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Piezo Generator: a casing on a horizontal shaft ({@code HORIZONTAL_AXIS}) with a polished Storm Quartz core.
 * Every strike of a Mechanical Press above it turns it for a moment (see {@link PiezoGeneratorBlockEntity}).
 */
public class PiezoGeneratorBlock extends HorizontalAxisKineticBlock implements IBE<PiezoGeneratorBlockEntity> {

    public PiezoGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<PiezoGeneratorBlockEntity> getBlockEntityClass() {
        return PiezoGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PiezoGeneratorBlockEntity> getBlockEntityType() {
        return QuartzStorm.PIEZO_GENERATOR_BE.get();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
