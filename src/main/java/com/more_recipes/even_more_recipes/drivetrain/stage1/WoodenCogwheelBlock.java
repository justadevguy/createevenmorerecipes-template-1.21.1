package com.more_recipes.even_more_recipes.drivetrain.stage1;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Early-game wooden cogwheel capped at 64 RPM; pops into drops if driven faster.
 */
public class WoodenCogwheelBlock extends CogWheelBlock {

    public WoodenCogwheelBlock(Properties properties) {
        super(false, properties);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return DrivetrainStage1.WOODEN_COGWHEEL_BE.get();
    }
}
