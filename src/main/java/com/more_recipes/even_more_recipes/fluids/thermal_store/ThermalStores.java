package com.more_recipes.even_more_recipes.fluids.thermal_store;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the Molten Salt Thermal Store (F4b, C11). */
public final class ThermalStores {

    public static final DeferredBlock<ThermalStoreBlock> STORE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "molten_salt_thermal_store", ThermalStoreBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5.0f, 6.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> ThermalStoreBlock.isServing(state) && state.getValue(ThermalStoreBlock.PART).isTop() ? 13 : 0));
    public static final DeferredItem<BlockItem> STORE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STORE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThermalStoreBlockEntity>> STORE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("molten_salt_thermal_store", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ThermalStoreBlockEntity(ThermalStores.STORE_BE.get(), pos, state), STORE.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ThermalStoreDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("molten_salt_thermal_store", ThermalStoreDisplaySource::new);

    private ThermalStores() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(STORE.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STORE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STORE_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(STORE_ITEM.toStack());
    }
}
