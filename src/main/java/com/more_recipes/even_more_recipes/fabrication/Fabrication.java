package com.more_recipes.even_more_recipes.fabrication;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.caster.DieCasters;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Fabrication update: one machine per metal tier that turns metal into boilerplate parts at better yields than
 * crafting (Stamping Press, Extruder, Sand Caster, Gear Hobber, Die Caster). This holder owns the hook points only; every machine
 * gets its own sub-package with a sub-holder, hooked in with ONE line in each method below (and one in
 * {@code client/FabricationClient}), as in the Industry. See {@code guide/systems/fabrication.md}.
 */
public final class Fabrication {

    /** The Fabrication machines' Display Sources (lang {@code createevenmorerecipes.display_source.<id>.*}); bound in {@link #commonSetup}. */
    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    private Fabrication() {}

    /** Called from the mod constructor: loading the holders adds their blocks, items, block entities and recipe types. */
    public static void init() {
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses.init();
        com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers.init();
        DieCasters.init();
        com.more_recipes.even_more_recipes.fabrication.extruder.Extruders.init();
        com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.init();
        com.more_recipes.even_more_recipes.bitsbobs.BitsBobs.init(); // Bits & Bobs
        com.more_recipes.even_more_recipes.components.Components.init(); // Small Items
        FabricationDisplaySources.init();
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, Display Sources, ...). */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses.register(modEventBus);
        com.more_recipes.even_more_recipes.bitsbobs.BitsBobs.register(modEventBus); // Bits & Bobs (component, menus)
    }

    /** Common setup, inside {@code enqueueWork}: stress values, Display Sources, arm points. */
    public static void commonSetup() {
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses.commonSetup();
        com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers.commonSetup();
        DieCasters.commonSetup();
        com.more_recipes.even_more_recipes.fabrication.extruder.Extruders.commonSetup();
        com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.commonSetup();
        com.more_recipes.even_more_recipes.bitsbobs.BitsBobs.commonSetup(); // Bits & Bobs (needs the Display Source above registered)
        com.more_recipes.even_more_recipes.components.Components.commonSetup(); // Small Items (same)
        FabricationDisplaySources.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers.registerCapabilities(event);
        DieCasters.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fabrication.extruder.Extruders.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.registerCapabilities(event);
        com.more_recipes.even_more_recipes.bitsbobs.BitsBobs.registerCapabilities(event);
        com.more_recipes.even_more_recipes.components.Components.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order, after the Industry's. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // stage hooks: one line per machine
        items.addAll(com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers.tabItems());
        items.addAll(DieCasters.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fabrication.extruder.Extruders.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.bitsbobs.BitsBobs.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.components.Components.tabItems());
        return items;
    }
}
