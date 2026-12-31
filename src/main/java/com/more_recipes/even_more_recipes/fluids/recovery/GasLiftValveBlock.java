package com.more_recipes.even_more_recipes.fluids.recovery;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Gas Lift Valve: set beside a Wellhead, it lets Petroleum Gas back down the well so the oil comes up faster. */
public class GasLiftValveBlock extends Block implements IBE<GasLiftValveBlockEntity> {

    public GasLiftValveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<GasLiftValveBlockEntity> getBlockEntityClass() {
        return GasLiftValveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasLiftValveBlockEntity> getBlockEntityType() {
        return RecoveryWorks.GAS_LIFT_VALVE.type().get();
    }
}
