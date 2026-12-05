package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

/** Create's protected fuel fields; liquid fuel from pipes sets them (see workshop/BurnerFluidFuel). */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public interface BlazeBurnerFuelAccessor {

    @Accessor(value = "activeFuel", remap = false)
    void createevenmorerecipes$setActiveFuel(FuelType fuel);

    @Accessor(value = "remainingBurnTime", remap = false)
    void createevenmorerecipes$setRemainingBurnTime(int ticks);
}
