package com.more_recipes.even_more_recipes.advanced_logistics.arm;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Arm with its own block entity type (see {@link AdvancedArm}). */
public class AdvancedArmBlock extends ArmBlock {

    public AdvancedArmBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends ArmBlockEntity> getBlockEntityType() {
        return AdvancedLogistics.ADVANCED_MECHANICAL_ARM_BE.get();
    }
}
