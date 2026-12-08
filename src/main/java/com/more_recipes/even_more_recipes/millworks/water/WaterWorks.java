package com.more_recipes.even_more_recipes.millworks.water;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
 * Millworks stage M5a, Water: the Water Tower and Compressed Water Tower (stackable rain-fed tanks with gravity feed),
 * the Pitcher Pump, the Hydraulic Ram and the Bilge Pump. See {@code guide/systems/millworks.md}.
 */
public final class WaterWorks {

    private static BlockBehaviour.Properties tower(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(colour).sound(SoundType.NETHERITE_BLOCK)
            .strength(4.0f, 6.0f).requiresCorrectToolForDrops().noOcclusion();
    }

    public static final DeferredBlock<WaterTowerBlock> WATER_TOWER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "water_tower", p -> new WaterTowerBlock(p, false), tower(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> WATER_TOWER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WATER_TOWER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTowerBlockEntity>> WATER_TOWER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("water_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WaterTowerBlockEntity(WaterWorks.WATER_TOWER_BE.get(), pos, state, false),
            WATER_TOWER.get()).build(null));

    public static final DeferredBlock<WaterTowerBlock> COMPRESSED_WATER_TOWER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_water_tower", p -> new WaterTowerBlock(p, true), tower(MapColor.METAL));
    public static final DeferredItem<BlockItem> COMPRESSED_WATER_TOWER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_WATER_TOWER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTowerBlockEntity>> COMPRESSED_WATER_TOWER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_water_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WaterTowerBlockEntity(WaterWorks.COMPRESSED_WATER_TOWER_BE.get(), pos, state, true),
            COMPRESSED_WATER_TOWER.get()).build(null));

    public static final Machine<PitcherPumpBlock, PitcherPumpBlockEntity> PITCHER_PUMP = WorkshopMachines.register(
        "pitcher_pump", PitcherPumpBlock::new, PitcherPumpBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<HydraulicRamBlock, HydraulicRamBlockEntity> HYDRAULIC_RAM = WorkshopMachines.register(
        "hydraulic_ram", HydraulicRamBlock::new, HydraulicRamBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<BilgePumpBlock, BilgePumpBlockEntity> BILGE_PUMP = WorkshopMachines.register(
        "bilge_pump", BilgePumpBlock::new, BilgePumpBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, WaterTowerDisplaySource> WATER_TOWER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("water_tower", WaterTowerDisplaySource::new);

    private WaterWorks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(PITCHER_PUMP.block(), PitcherPumpBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(BILGE_PUMP.block(), BilgePumpBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(WATER_TOWER.get(), WATER_TOWER_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_WATER_TOWER.get(), WATER_TOWER_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_TOWER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_WATER_TOWER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BILGE_PUMP.type().get(), (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(WATER_TOWER_ITEM.get()), new ItemStack(COMPRESSED_WATER_TOWER_ITEM.get()),
            PITCHER_PUMP.stack(), HYDRAULIC_RAM.stack(), BILGE_PUMP.stack());
    }
}
