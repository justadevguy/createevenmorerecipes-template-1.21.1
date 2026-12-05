package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;

import net.minecraft.world.item.crafting.Recipe;

/** The recipes a basin operator could start now (protected in Create); used by {@code thermal.HeatDemand}. */
@Mixin(value = BasinOperatingBlockEntity.class, remap = false)
public interface BasinOperatingBlockEntityInvoker {

    @Invoker(value = "getMatchingRecipes", remap = false)
    List<Recipe<?>> createevenmorerecipes$getMatchingRecipes();
}
