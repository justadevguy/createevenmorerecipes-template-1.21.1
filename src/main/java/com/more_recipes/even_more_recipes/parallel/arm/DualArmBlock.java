package com.more_recipes.even_more_recipes.parallel.arm;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Arm block with its own block entity type: {@link DualArmBlockEntity}, which has two hands. */
public class DualArmBlock extends ArmBlock {

    /** Stress per RPM compared to Create's arm (two arms' worth). */
    public static final double STRESS_MULTIPLIER = 2;

    /** True for the Compressed Dual Mechanical Arm (its own block entity type). */
    public final boolean compressed;

    public DualArmBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    public BlockEntityType<? extends ArmBlockEntity> getBlockEntityType() {
        return compressed ? ParallelMachines.COMPRESSED_DUAL_ARM_BE.get() : ParallelMachines.DUAL_ARM_BE.get();
    }
}
