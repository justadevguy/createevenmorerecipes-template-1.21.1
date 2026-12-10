package com.more_recipes.even_more_recipes.oilworks.fuel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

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

/**
 * Oil Works S3: fuel logistics. The Jerrycan ({@code jerrycan}, 2000 mB), the Fuel Pump ({@code fuel_pump}, Cast Iron,
 * 4000 mB) and the fuel grades ({@link FuelGrades}). Hooked into {@code OilWorks} with one line per method.
 */
public final class OilFuel {

    public static final DeferredItem<JerrycanItem> JERRYCAN =
        CreateEvenMoreRecipes.ITEMS.registerItem("jerrycan", JerrycanItem::new);

    public static final DeferredBlock<FuelPumpBlock> FUEL_PUMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fuel_pump", FuelPumpBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> FUEL_PUMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FUEL_PUMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelPumpBlockEntity>> FUEL_PUMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fuel_pump", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FuelPumpBlockEntity(OilFuel.FUEL_PUMP_BE.get(), pos, state), FUEL_PUMP.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, FuelPumpDisplaySource> FUEL_PUMP_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("fuel_pump", FuelPumpDisplaySource::new);

    private OilFuel() {}

    /** Loading the class registers the items, blocks and block entity types. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code enqueueWork}: the Display Source binding and the fuel grades. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(FUEL_PUMP.get(), FUEL_PUMP_DISPLAY_SOURCE.get());
        FuelGrades.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new JerrycanItem.Handler(stack), JERRYCAN);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FUEL_PUMP_BE.get(), (be, side) -> be.pipeHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(JERRYCAN.toStack(), FUEL_PUMP_ITEM.toStack());
    }
}
