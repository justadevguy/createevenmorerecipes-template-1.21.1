package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

/** Create's refreshCapability() is package-private; this lets our capability provider call it. */
@Mixin(FluidTankBlockEntity.class)
public interface FluidTankBlockEntityAccessor {
    @Invoker(value = "refreshCapability", remap = false)
    void createevenmorerecipes$refreshCapability();
}
