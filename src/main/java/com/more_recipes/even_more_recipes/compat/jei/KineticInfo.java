package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.kinetic.goggles.KineticGoggles;
import com.more_recipes.even_more_recipes.kinetic.heat.KineticHeat;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticWireless;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages for the Kinetic tier's blocks whose workings aren't obvious from their recipe: what each does and
 * its numbers (the lang keys are {@code createevenmorerecipes.info.kinetic.*}; the numbers are copied by hand from the
 * block entities, so update both together). The Steel Drill's page is registered in {@link CreateEvenMoreRecipesJEI}.
 */
final class KineticInfo {

    private static final String KEY = "createevenmorerecipes.info.kinetic.";

    static void register(IRecipeRegistration registration) {
        page(registration, "mechanism", KineticTier.KINETIC_MECHANISM.get());
        page(registration, "combustion", KineticTier.COMBUSTION_ENGINE.get(), KineticTier.COMPRESSED_COMBUSTION_ENGINE.get());
        page(registration, "treadwheel", KineticTier.TREADWHEEL.get());
        page(registration, "steel_sail", KineticTier.STEEL_SAIL.get());
        page(registration, "accumulator", KineticTier.FLYWHEEL_ACCUMULATOR.get(), KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR.get());
        page(registration, "clockwork_spring", KineticTier.CLOCKWORK_SPRING.get());
        page(registration, "lubricator", KineticTier.LUBRICATOR.get());
        page(registration, "monitor", KineticTier.KINETIC_MONITOR.get());
        page(registration, "ratio_gearbox", KineticTier.RATIO_GEARBOX.get());
        page(registration, "governor", KineticTier.KINETIC_GOVERNOR.get());
        page(registration, "breaker", KineticTier.OVERLOAD_BREAKER.get());
        page(registration, "wireless", KineticWireless.TRANSMITTER.get(), KineticWireless.RECEIVER.get());
        page(registration, "friction_heater", KineticHeat.FRICTION_HEATER.get());
        page(registration, "bearing", KineticHeat.STEEL_MECHANICAL_BEARING.get());
        page(registration, "goggles", KineticGoggles.ITEM.get());
        page(registration, "piston", SteelMovers.STEEL_MECHANICAL_PISTON.get(), SteelMovers.STICKY_STEEL_MECHANICAL_PISTON.get());
        page(registration, "pulley", SteelMovers.STEEL_ROPE_PULLEY.get());
        page(registration, "gantry", SteelMovers.STEEL_GANTRY_CARRIAGE.get());

        // Gear Oil has no bucket: its page is on the fluid itself (as for Tailings).
        registration.addIngredientInfo(new FluidStack(KineticTier.GEAR_OIL.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "gear_oil"));
    }

    private static void page(IRecipeRegistration registration, String name, ItemLike... items) {
        List<ItemStack> stacks = Arrays.stream(items).map(ItemStack::new).toList();
        registration.addItemStackInfo(stacks, Component.translatable(KEY + name));
    }

    private KineticInfo() {}
}
