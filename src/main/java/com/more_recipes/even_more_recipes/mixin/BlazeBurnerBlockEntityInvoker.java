package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.world.item.ItemStack;

/** Create's fuel insertion (protected); the Burner Controller feeds burners through it, as a player's click does. */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public interface BlazeBurnerBlockEntityInvoker {

    @Invoker(value = "tryUpdateFuel", remap = false)
    boolean createevenmorerecipes$tryUpdateFuel(ItemStack stack, boolean forceOverflow, boolean simulate);
}
