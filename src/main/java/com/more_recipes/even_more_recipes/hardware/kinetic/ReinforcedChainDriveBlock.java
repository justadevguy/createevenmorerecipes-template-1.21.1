package com.more_recipes.even_more_recipes.hardware.kinetic;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Heavy-duty chain drive built with Reinforced Chain and Bronze Bushings: half the stress impact of a standard drive.
 */
public class ReinforcedChainDriveBlock extends ChainDriveBlock {

    public ReinforcedChainDriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return HardwareKinetic.REINFORCED_CHAIN_DRIVE_BE.get();
    }
}
