package com.more_recipes.even_more_recipes.fluids3.earth;

import java.util.List;
import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.water.HotSpringFeature;
import com.more_recipes.even_more_recipes.fluids3.earth.water.RainCatcherBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.water.RainCatcherBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.water.SpaBathBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.water.SpaBathBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Sub-holder of Earth Fluids: Rain Catcher, Atmospheric Water Generator, Spa Bath and the Hot Spring feature.
 * See {@code guide/systems/fluid-expansion-3.md}.
 */
public final class Water {

    public static final Machine<RainCatcherBlock, RainCatcherBlockEntity> RAIN_CATCHER = WorkshopMachines.register("rain_catcher",
        p -> new RainCatcherBlock(p, false), RainCatcherBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_ORANGE).strength(2.0f, 4.0f).sound(SoundType.COPPER));
    /** The Compressed Rain Catcher: a barrel with 8x the tank that collects 8x as fast. */
    public static final Machine<RainCatcherBlock, RainCatcherBlockEntity> RAIN_BARREL = WorkshopMachines.register("rain_barrel",
        p -> new RainCatcherBlock(p, true), RainCatcherBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_BROWN).strength(2.5f, 5.0f).sound(SoundType.COPPER));
    public static final Machine<AtmosphericWaterGeneratorBlock, AtmosphericWaterGeneratorBlockEntity> ATMOSPHERIC_WATER_GENERATOR =
        WorkshopMachines.register("atmospheric_water_generator", p -> new AtmosphericWaterGeneratorBlock(p, false),
            AtmosphericWaterGeneratorBlockEntity::new, WorkshopMachines.properties(MapColor.GOLD).strength(3.0f, 6.0f));
    public static final Machine<AtmosphericWaterGeneratorBlock, AtmosphericWaterGeneratorBlockEntity> COMPRESSED_ATMOSPHERIC_WATER_GENERATOR =
        WorkshopMachines.register("compressed_atmospheric_water_generator", p -> new AtmosphericWaterGeneratorBlock(p, true),
            AtmosphericWaterGeneratorBlockEntity::new, WorkshopMachines.properties(MapColor.GOLD).strength(3.5f, 7.0f));
    public static final Machine<SpaBathBlock, SpaBathBlockEntity> SPA_BATH = WorkshopMachines.register("spa_bath",
        SpaBathBlock::new, SpaBathBlockEntity::new,
        WorkshopMachines.properties(MapColor.STONE).strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops());

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<Feature<?>, HotSpringFeature> HOT_SPRING = FEATURES.register("hot_spring", HotSpringFeature::new);

    private Water() {}

    /** Loading the class adds the blocks, items, block entity types and the feature to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(ATMOSPHERIC_WATER_GENERATOR.block(), AtmosphericWaterGeneratorBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.block(), AtmosphericWaterGeneratorBlockEntity.STRESS_IMPACT, true);
        for (Machine<?, ?> machine : List.of(RAIN_CATCHER, RAIN_BARREL, ATMOSPHERIC_WATER_GENERATOR, COMPRESSED_ATMOSPHERIC_WATER_GENERATOR, SPA_BATH))
            DisplaySource.BY_BLOCK.add(machine.block().get(), Earth.MACHINE_DISPLAY.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RAIN_CATCHER.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RAIN_BARREL.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ATMOSPHERIC_WATER_GENERATOR.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPA_BATH.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(RAIN_CATCHER.stack(), RAIN_BARREL.stack(), ATMOSPHERIC_WATER_GENERATOR.stack(), COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.stack(),
            SPA_BATH.stack());
    }

    /** JEI info pages: one per item, text key {@code createevenmorerecipes.info.fluids3.<id>}. */
    public static void registerInfo(BiConsumer<ItemStack, String> info) {
        info.accept(RAIN_CATCHER.stack(), "rain_catcher");
        info.accept(RAIN_BARREL.stack(), "compressed_power");
        info.accept(COMPRESSED_ATMOSPHERIC_WATER_GENERATOR.stack(), "compressed_power");
        info.accept(ATMOSPHERIC_WATER_GENERATOR.stack(), "atmospheric_water_generator");
        info.accept(SPA_BATH.stack(), "spa_bath");
    }
}
