package com.more_recipes.even_more_recipes.util.tower;

import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** What one tank or store of tools/tables/towers_table.py holds: footprint up to {@code width} square, up to {@code height} high. */
public record TowerSpec(String id, int width, int height, int perBlock, String holds) {

    public boolean acceptsFluid(FluidStack stack) {
        if (holds.equals("any"))
            return true;
        if (holds.equals("gas"))
            return FluidHazards.isGas(stack);
        if (holds.equals("liquid"))
            return !FluidHazards.isGas(stack);
        for (String entry : holds.split(" ")) {
            if (entry.startsWith("#")
                ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(entry.substring(1))))
                : BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString().equals(entry))
                return true;
        }
        return false;
    }

    public boolean acceptsItem(ItemStack stack) {
        if (holds.equals("any"))
            return true;
        for (String entry : holds.split(" ")) {
            if (entry.startsWith("#")
                ? stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(entry.substring(1))))
                : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(entry))
                return true;
        }
        return false;
    }
}
