package com.more_recipes.even_more_recipes.fluids3.earth;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids3.FluidMachineDisplaySource;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlock.Kind;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerFuel;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fluid Expansion III chat 1, Earth Fluids: the Aquifer Well and Geothermal Well (deposits in {@link EarthDeposits}), the
 * Geothermal Brine fuel of the Heat Exchanger, and the hooks of {@link Water} (Rain Catcher, Atmospheric Water Generator, Spa
 * Bath, Hot Spring). See {@code guide/systems/fluid-expansion-3.md}.
 */
public final class Earth {

    public static BlockBehaviour.Properties castIron() {
        return WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    public static final Machine<EarthWellBlock, EarthWellBlockEntity> AQUIFER_WELL = WorkshopMachines.register("aquifer_well",
        p -> new EarthWellBlock(p, Kind.AQUIFER, false), EarthWellBlockEntity::new, castIron());
    public static final Machine<EarthWellBlock, EarthWellBlockEntity> COMPRESSED_AQUIFER_WELL = WorkshopMachines.register("compressed_aquifer_well",
        p -> new EarthWellBlock(p, Kind.AQUIFER, true), EarthWellBlockEntity::new, castIron());
    public static final Machine<EarthWellBlock, EarthWellBlockEntity> GEOTHERMAL_WELL = WorkshopMachines.register("geothermal_well",
        p -> new EarthWellBlock(p, Kind.GEOTHERMAL, false), EarthWellBlockEntity::new, castIron());
    public static final Machine<EarthWellBlock, EarthWellBlockEntity> COMPRESSED_GEOTHERMAL_WELL = WorkshopMachines.register("compressed_geothermal_well",
        p -> new EarthWellBlock(p, Kind.GEOTHERMAL, true), EarthWellBlockEntity::new, castIron());

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, EarthWellDisplaySource> WELL_DISPLAY =
        DISPLAY_SOURCES.register("earth_well", EarthWellDisplaySource::new);
    /** Tank lines of every other Fluid Expansion III machine (chat 4). */
    public static final DeferredHolder<DisplaySource, FluidMachineDisplaySource> MACHINE_DISPLAY =
        DISPLAY_SOURCES.register("fluid_machine", FluidMachineDisplaySource::new);

    private Earth() {}

    public static void init() {
        Water.init();
    }

    public static void register(IEventBus modEventBus) {
        EarthDeposits.ATTACHMENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        Water.register(modEventBus);
    }

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(AQUIFER_WELL.block().get(), WELL_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(GEOTHERMAL_WELL.block().get(), WELL_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_AQUIFER_WELL.block().get(), WELL_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_GEOTHERMAL_WELL.block().get(), WELL_DISPLAY.get());
        // Geothermal Brine: Heated without a fuel (the brine is the heat), 8 mB per 60 ticks of work, 1 Salt per 500 mB.
        HeatExchangerFuel.register("geothermal_brine", HeatExchangerFuel.of(() -> Fluids3.GEOTHERMAL_BRINE.source().get()),
            HeatLevel.KINDLED, 8, ExpansionItems.SALT, 500);
        Water.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AQUIFER_WELL.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GEOTHERMAL_WELL.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_AQUIFER_WELL.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_GEOTHERMAL_WELL.type().get(), (be, side) -> be.fluidHandler());
        Water.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(AQUIFER_WELL.stack(), GEOTHERMAL_WELL.stack(), COMPRESSED_AQUIFER_WELL.stack(),
            COMPRESSED_GEOTHERMAL_WELL.stack()));
        items.addAll(Water.tabItems());
        return items;
    }
}
