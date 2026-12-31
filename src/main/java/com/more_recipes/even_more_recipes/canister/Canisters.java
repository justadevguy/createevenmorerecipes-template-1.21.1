package com.more_recipes.even_more_recipes.canister;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fluid Canisters: handheld items that carry many buckets of one fluid. The fluid is stored in the
 * {@link #FLUID_CONTENT} data component and exposed through NeoForge's {@link FluidHandlerItemStack}, so Create's
 * spout, item drain and tank clicks (and other mods) see an ordinary fluid container. {@link CanisterItem} adds
 * bulk transfer to blocks and bucket-like use in the world.
 */
public final class Canisters {
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID_CONTENT =
        COMPONENTS.registerComponentType("fluid_content", b -> b
            .persistent(SimpleFluidContent.CODEC)
            .networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    public static final int BUCKET = 1000;

    public static final DeferredItem<CanisterItem> COPPER = canister("copper_canister", 16);
    public static final DeferredItem<CanisterItem> IRON = canister("iron_canister", 32);
    public static final DeferredItem<CanisterItem> GALVANIZED = canister("galvanized_canister", 48);
    public static final DeferredItem<CanisterItem> BRONZE = canister("bronze_canister", 64);
    public static final DeferredItem<CanisterItem> CAST_IRON = canister("cast_iron_canister", 96);
    public static final DeferredItem<CanisterItem> STEEL = canister("steel_canister", 128);
    public static final DeferredItem<CanisterItem> TITANIUM = canister("titanium_canister", 192);
    public static final DeferredItem<CanisterItem> CARBON_STEEL = canister("carbon_steel_canister", 224);
    public static final DeferredItem<CanisterItem> BLAZESTEEL = canister("blazesteel_canister", 256,
        new Item.Properties().stacksTo(1).fireResistant());
    public static final DeferredItem<CanisterItem> CRYOSTEEL = canister("cryosteel_canister", 288);

    private Canisters() {}

    private static DeferredItem<CanisterItem> canister(String id, int buckets) {
        return canister(id, buckets, new Item.Properties().stacksTo(1));
    }

    private static DeferredItem<CanisterItem> canister(String id, int buckets, Item.Properties properties) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new CanisterItem(buckets * BUCKET, p), properties);
    }

    public static List<DeferredItem<CanisterItem>> all() {
        return List.of(COPPER, IRON, GALVANIZED, BRONZE, CAST_IRON, STEEL, TITANIUM, CARBON_STEEL, BLAZESTEEL, CRYOSTEEL);
    }

    /** Called from the mod constructor; also loads this class so the items are added to ITEMS in time. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (DeferredItem<CanisterItem> canister : all()) {
            int capacity = canister.get().capacity;
            event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new FluidHandlerItemStack(FLUID_CONTENT, stack, capacity), canister);
        }
    }
}
