package com.more_recipes.even_more_recipes.parallel.arm;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Arm block with its own block entity type: {@link DualArmBlockEntity}, which has two hands. */
public class DualArmBlock extends ArmBlock {

    /** Stress per RPM compared to Create's arm (two arms' worth). */
    public static final double STRESS_MULTIPLIER = 2;

    public DualArmBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends ArmBlockEntity> getBlockEntityType() {
        return ParallelMachines.DUAL_ARM_BE.get();
    }
}
