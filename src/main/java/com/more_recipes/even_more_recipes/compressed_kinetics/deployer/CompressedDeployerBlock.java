package com.more_recipes.even_more_recipes.compressed_kinetics.deployer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's deployer with its own block entity type (see {@link CompressedDeployerBlockEntity}). */
public class CompressedDeployerBlock extends DeployerBlock {

    /** Stress per RPM compared to Create's deployer. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedDeployerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DeployerBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_DEPLOYER_BE.get();
    }
}
