package com.more_recipes.even_more_recipes.travel.flight;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.oilworks.fuel.JerrycanItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The fuel tank inside jetpacks and the Glider Booster: one fuel of the {@code jerrycan_fuels} tag in the
 * {@link Canisters#FLUID_CONTENT} component. Jet grade fuels ({@code jet_grade_fuels}) burn half as fast.
 */
public final class FlightTank {

    /** Implemented by every item with a fuel tank. */
    public interface Holder {
        int capacity();
    }

    public static final TagKey<Fluid> JET_GRADE =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jet_grade_fuels"));
    public static final int BAR_COLOR = 0xE0A020;

    private FlightTank() {}

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    public static int amount(ItemStack stack) {
        return contents(stack).getAmount();
    }

    /** mB a use of {@code base} mB really costs with the fuel held. */
    public static int cost(ItemStack stack, int base) {
        return contents(stack).is(JET_GRADE) ? Math.max(1, base / 2) : base;
    }

    /** Burns up to {@code mb}, emptying the tank at the end. */
    public static void burn(ItemStack stack, int mb) {
        FluidStack held = contents(stack);
        if (held.getAmount() <= mb)
            stack.remove(Canisters.FLUID_CONTENT.get());
        else
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held.copyWithAmount(held.getAmount() - mb)));
    }

    public static int barWidth(ItemStack stack, int capacity) {
        return Math.min(13, Math.round(13f * amount(stack) / capacity));
    }

    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container, int capacity) {
            super(Canisters.FLUID_CONTENT, container, capacity);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return JerrycanItem.canCarry(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return JerrycanItem.canCarry(fluid);
        }
    }
}
