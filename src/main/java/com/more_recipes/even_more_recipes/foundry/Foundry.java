package com.more_recipes.even_more_recipes.foundry;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoves;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaces;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Foundry update: the Cast Iron tier between Bronze and Steel (Blast Furnace temperature, Coke Firebox, Hot Blast
 * Stove, Bessemer Converter, Sand Caster, Cast Iron fluid tier, parts and decor). See {@code guide/systems/foundry.md}.
 *
 * Every stage has its own sub-package and sub-holder, hooked in with ONE line per method below, in its own commented
 * block, so parallel branches only add lines. A stage never reads another stage's Java fields: it refers to the other
 * stage's blocks, items and fluids by id or tag (see the guide's "Contract" section).
 */
public final class Foundry {

    private Foundry() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        FoundryFluids.init();
        // F1 Materials
        com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials.init();
        // F2 Cast Iron fluid tier
        // F3 Coke Firebox
        com.more_recipes.even_more_recipes.foundry.firebox.Fireboxes.init();
        // F4 Decor, Skillet, Slag
        com.more_recipes.even_more_recipes.foundry.decor.FoundryDecor.init();
        // F5 Blast Furnace
        BlastFurnaces.init();
        // F6 Hot Blast Stove
        HotBlastStoves.init();
        // F7 Bessemer Converter
        com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters.init();
        // F8 Sand Caster
        // F9 Hardware, Casing, Dies
        com.more_recipes.even_more_recipes.foundry.casing.CastIronCasing.init();
        // F10 Pyrometer
        com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers.init();
        // F11 Coke Oven Gas
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, Display Sources, ...). */
    public static void register(IEventBus modEventBus) {
        // F1 Materials
        // F3 Coke Firebox
        // F5 Blast Furnace
        BlastFurnaces.register(modEventBus);
        // F6 Hot Blast Stove
        // F7 Bessemer Converter
        // F8 Sand Caster
        // F9 Hardware, Casing, Dies
        // F10 Pyrometer
        com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers.register(modEventBus);
        // F12 Advancements
        FoundryAdvancements.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, BoilerHeater, fuels, Display Sources. */
    public static void commonSetup() {
        // F1 Materials
        // F3 Coke Firebox
        com.more_recipes.even_more_recipes.foundry.firebox.Fireboxes.commonSetup();
        // F4 Decor, Skillet, Slag
        com.more_recipes.even_more_recipes.foundry.decor.FoundryDecor.commonSetup();
        // F5 Blast Furnace
        BlastFurnaces.commonSetup();
        // F6 Hot Blast Stove
        // F7 Bessemer Converter
        // F8 Sand Caster
        // F9 Hardware, Casing, Dies
        com.more_recipes.even_more_recipes.foundry.casing.CastIronCasing.commonSetup();
        // F10 Pyrometer
        com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers.commonSetup();
        // F11 Coke Oven Gas
        com.more_recipes.even_more_recipes.foundry.gas.CokeOvenGas.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // F3 Coke Firebox
        com.more_recipes.even_more_recipes.foundry.firebox.Fireboxes.registerCapabilities(event);
        // F5 Blast Furnace
        BlastFurnaces.registerCapabilities(event);
        // F6 Hot Blast Stove
        HotBlastStoves.registerCapabilities(event);
        // F7 Bessemer Converter
        com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters.registerCapabilities(event);
        // F8 Sand Caster
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // F1 Materials
        items.addAll(com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials.tabItems());
        // F2 Cast Iron fluid tier (its blocks go in the tiered fluids' own tab code)
        // F3 Coke Firebox
        com.more_recipes.even_more_recipes.foundry.firebox.Fireboxes.tabItems(items);
        // F4 Decor, Skillet, Slag
        items.addAll(com.more_recipes.even_more_recipes.foundry.decor.FoundryDecor.tabItems());
        // F5 Blast Furnace
        items.addAll(BlastFurnaces.tabItems());
        // F6 Hot Blast Stove
        items.addAll(HotBlastStoves.tabItems());
        // F7 Bessemer Converter
        items.addAll(com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters.tabItems());
        // F8 Sand Caster
        // F9 Hardware, Casing, Dies
        com.more_recipes.even_more_recipes.foundry.casing.CastIronCasing.tabItems(items);
        // F10 Pyrometer
        com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers.tabItems(items);
        return items;
    }
}
