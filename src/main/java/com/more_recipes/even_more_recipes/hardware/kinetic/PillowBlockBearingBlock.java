package com.more_recipes.even_more_recipes.hardware.kinetic;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inline industrial shaft support or spring tensioner with zero stress impact.
 */
public class PillowBlockBearingBlock extends ShaftBlock {

    private final boolean tensioner;

    public PillowBlockBearingBlock(Properties properties, boolean tensioner) {
        super(properties);
        this.tensioner = tensioner;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, getPreferredAxis(context) != null
            ? getPreferredAxis(context)
            : context.getNearestLookingDirection().getAxis());
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return tensioner ? HardwareKinetic.SPRING_TENSIONER_BE.get() : HardwareKinetic.PILLOW_BEARING_BE.get();
    }
}
