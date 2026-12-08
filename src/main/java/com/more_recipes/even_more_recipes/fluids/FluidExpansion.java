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
        com.more_recipes.even_more_recipes.fluids.settling.Settling.init(); // F3b
        com.more_recipes.even_more_recipes.fluids.blender.Blender.init();
        com.more_recipes.even_more_recipes.fluids.dip.Dips.init();
        com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.init();
    }

    /** Mod constructor: our own registers (none yet; fluids ride on OreProcessing's registers, already bound). */
    public static void register(IEventBus modEventBus) {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        ExpansionLiquidBlock.registerInteractions();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        com.more_recipes.even_more_recipes.fluids.settling.Settling.registerCapabilities(event); // F3b
        com.more_recipes.even_more_recipes.fluids.blender.Blender.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.dip.Dips.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.registerCapabilities(event);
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
        items.addAll(com.more_recipes.even_more_recipes.fluids.settling.Settling.tabItems()); // F3b
        items.addAll(com.more_recipes.even_more_recipes.fluids.blender.Blender.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.dip.Dips.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.tabItems());
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.bucket() != null) items.add(fluid.bucket().toStack());
        }
        return items;
    }
}
