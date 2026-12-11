package com.more_recipes.even_more_recipes.utility_alloys;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyHearths;
import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyingRecipe;
import com.more_recipes.even_more_recipes.utility_alloys.heater.InductionHeaters;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBaths;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingRecipe;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Utility Alloys & All-Purpose Ingots update: 12 utility metals with full hardware sets,
 * Alloy Hearth, Tempering Bath, Kinetic Induction Heater (each with Compressed tiers),
 * and Alloy Machine Upgrades.
 */
public final class UtilityAlloys {

    public static final AlloyRecipeType ALLOYING = AlloyRecipeType.create("alloying", AlloyingRecipe::new);
    public static final AlloyRecipeType TEMPERING = AlloyRecipeType.create("tempering", TemperingRecipe::new);

    private UtilityAlloys() {}

    public static void init() {
        UtilityMetals.init();
        InductionHeaters.init();
        AlloyHearths.init();
        TemperingBaths.init();
    }

    public static void register(IEventBus modEventBus) {
        AlloyRecipeType.register(modEventBus);
        InductionHeaters.register(modEventBus);
        AlloyHearths.register(modEventBus);
        TemperingBaths.register(modEventBus);
    }

    public static void commonSetup() {
        InductionHeaters.commonSetup();
        AlloyHearths.commonSetup();
        TemperingBaths.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        AlloyHearths.registerCapabilities(event);
        TemperingBaths.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(InductionHeaters.tabItems());
        items.addAll(AlloyHearths.tabItems());
        items.addAll(TemperingBaths.tabItems());
        items.addAll(UtilityMetals.tabItems());
        return items;
    }
}
