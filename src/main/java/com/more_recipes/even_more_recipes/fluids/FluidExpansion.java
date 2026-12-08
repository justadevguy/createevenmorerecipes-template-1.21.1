package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

/**
 * Fluid Expansion update holder (F0a): 61 fluids, 45 buckets and 8 placeable blocks, all registered on the existing
 * registers. See {@code guide/systems/fluid-expansion.md}.
 */
public final class FluidExpansion {

    private FluidExpansion() {}

    /** Mod constructor: loading the holder registers the fluids, buckets and blocks. */
    public static void init() {
        ExpansionFluids.init();
        ExpansionItems.init();
        // F3a: Tree Tap, Fermentation Vat, Evaporation Pan, Seawater Intake
        com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.init();
        com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.init();
        com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.init();
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.init();
    }

    /** Mod constructor: our own registers (none yet; fluids ride on OreProcessing's registers, already bound). */
    public static void register(IEventBus modEventBus) {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        ExpansionLiquidBlock.registerInteractions();
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.commonSetup(); // F3a
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // F3a
        com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.registerCapabilities(event);
        // NeoForge's CapabilityHooks registers FluidBucketWrapper only for items whose class is exactly BucketItem,
        // so the placeable buckets already have the capability; the SealedBucketItem subclass needs it from us.
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.bucket() != null && !fluid.placeable())
                event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new FluidBucketWrapper(stack),
                    fluid.bucket().get());
        }
    }

    /** The buckets, for the creative tab. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(ExpansionItems.tabItems());
        // F3a
        items.addAll(com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.tabItems());
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.bucket() != null) items.add(fluid.bucket().toStack());
        }
        return items;
    }
}
