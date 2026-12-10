package com.more_recipes.even_more_recipes.drivetrain.stage1;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Early-game wooden shaft capped at 64 RPM; pops into drops if driven faster.
 */
public class WoodenShaftBlock extends ShaftBlock {

    public WoodenShaftBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // Do not convert into Create's Andesite PoweredShaftBlock when placed next to a steam engine.
        return defaultBlockState().setValue(AXIS, getPreferredAxis(context) != null
            ? getPreferredAxis(context)
            : context.getNearestLookingDirection().getAxis());
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return DrivetrainStage1.WOODEN_SHAFT_BE.get();
    }
}
