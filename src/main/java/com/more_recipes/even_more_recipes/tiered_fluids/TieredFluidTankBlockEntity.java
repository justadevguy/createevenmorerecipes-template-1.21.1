package com.more_recipes.even_more_recipes.tiered_fluids;

import com.more_recipes.even_more_recipes.mixin.FluidTankBlockEntityAccessor;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class TieredFluidTankBlockEntity extends FluidTankBlockEntity {

    public TieredFluidTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * This tank's tier, from its block entity type. (Create's constructor already asks for the capacity, before
     * this class could set any field of its own.)
     */
    public FluidTier tier() {
        return FluidSet.tierOfTank(getType());
    }

    /** Lets pipes, spouts, etc. reach the tank. Create only registers this for its own tank type. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends TieredFluidTankBlockEntity> type) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            type,
            (be, context) -> {
                if (be.fluidCapability == null)
                    ((FluidTankBlockEntityAccessor) be).createevenmorerecipes$refreshCapability();
                return be.fluidCapability;
            });
    }
}
