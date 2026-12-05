package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

/** While {@link HeatDemand} probes, a basin reads as Superheated, so recipes waiting on heat still match. */
@Mixin(value = BasinRecipe.class, remap = false)
public class BasinRecipeHeatProbeMixin {

    @WrapOperation(method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;Z)Z",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;getHeatLevel()Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;"),
        remap = false)
    private static HeatLevel createevenmorerecipes$probeHeat(BasinBlockEntity basin, Operation<HeatLevel> original) {
        return HeatDemand.isProbing() ? HeatLevel.SEETHING : original.call(basin);
    }
}
