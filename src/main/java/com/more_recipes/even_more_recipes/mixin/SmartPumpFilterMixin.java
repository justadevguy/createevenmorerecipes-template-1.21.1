package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpControl;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Smart Mechanical Pump's filter. Create's pump behaviour (PumpFluidTransferBehaviour, package-private) does not
 * override canPullFluidFrom, so the base method answers for it: refuse fluid the pump's filter rejects, the same check
 * Create's Smart Fluid Pipe makes in its own behaviour.
 */
@Mixin(FluidTransportBehaviour.class)
public abstract class SmartPumpFilterMixin {

    @ModifyReturnValue(method = "canPullFluidFrom", at = @At("RETURN"), remap = false)
    private boolean createevenmorerecipes$smartPumpFilter(boolean canPull, FluidStack fluid, BlockState state,
                                                          Direction direction) {
        if (canPull && ((BlockEntityBehaviour) (Object) this).blockEntity instanceof SmartPumpControl pump)
            return pump.allowsFluid(fluid);
        return canPull;
    }
}
