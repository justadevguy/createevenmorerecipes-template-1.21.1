package com.more_recipes.even_more_recipes.parallel.arm;

import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Arm block with its own block entity type: {@link DualArmBlockEntity}, which has two hands. */
public class DualArmBlock extends ArmBlock {

    /** Stress per RPM compared to Create's arm (two arms' worth). */
    public static final double STRESS_MULTIPLIER = 2;

    /** Parallel, Routed or Compressed; each has its own block entity type. */
    public final ParallelTier tier;

    public DualArmBlock(Properties properties, ParallelTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public BlockEntityType<? extends ArmBlockEntity> getBlockEntityType() {
        return tier.pick(ParallelMachines.DUAL_ARM_BE, ParallelMachines.ROUTED_DUAL_ARM_BE, ParallelMachines.COMPRESSED_DUAL_ARM_BE).get();
    }
}
