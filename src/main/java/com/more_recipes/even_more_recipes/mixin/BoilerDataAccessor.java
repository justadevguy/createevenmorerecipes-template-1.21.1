package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.fluids.tank.BoilerData;

/** The boiler's actual level (heat limited by size and water), for Millworks steam consumers. */
@Mixin(BoilerData.class)
public interface BoilerDataAccessor {

    @Invoker(value = "getActualHeat", remap = false)
    int createevenmorerecipes$getActualHeat(int boilerSize);
}
