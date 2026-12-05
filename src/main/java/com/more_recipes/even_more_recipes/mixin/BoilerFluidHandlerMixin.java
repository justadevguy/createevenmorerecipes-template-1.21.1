package com.more_recipes.even_more_recipes.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.industry.fuels.IndustryFuels;
import com.simibubi.create.content.fluids.tank.BoilerData;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Distilled Water in boilers. An active boiler's tank exposes Create's {@code BoilerData.BoilerFluidHandler}, which
 * only takes water and adds every mB filled to the boiler's gathered water supply. This widens it (for Create's tanks
 * and every tiered one, since they all share {@code BoilerData}) to also take Distilled Water, which counts as
 * {@link IndustryFuels#DISTILLED_WATER_SUPPLY} mB of supply per mB. The amount reported as filled is unchanged.
 */
@Mixin(targets = "com.simibubi.create.content.fluids.tank.BoilerData$BoilerFluidHandler")
public abstract class BoilerFluidHandlerMixin {

    /** {@code isFluidValid} (which {@code fill} also asks first): water, or Distilled Water. */
    @WrapOperation(method = "isFluidValid",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/foundation/fluid/FluidHelper;isWater(Lnet/minecraft/world/level/material/Fluid;)Z"),
        remap = false)
    private boolean createevenmorerecipes$acceptDistilledWater(Fluid fluid, Operation<Boolean> original) {
        return original.call(fluid) || IndustryFuels.isDistilledWater(fluid);
    }

    /** {@code gatheredSupply += amount}: Distilled Water adds its amount again for each extra mB it is worth. */
    @WrapOperation(method = "fill",
        at = @At(value = "FIELD",
            target = "Lcom/simibubi/create/content/fluids/tank/BoilerData;gatheredSupply:I",
            opcode = Opcodes.PUTFIELD),
        remap = false)
    private void createevenmorerecipes$distilledSupply(BoilerData boiler, int supply, Operation<Void> original,
                                                       @Local(argsOnly = true) FluidStack resource) {
        if (IndustryFuels.isDistilledWater(resource.getFluid()))
            supply += resource.getAmount() * (IndustryFuels.DISTILLED_WATER_SUPPLY - 1);
        original.call(boiler, supply);
    }
}
