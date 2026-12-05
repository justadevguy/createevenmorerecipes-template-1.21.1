package com.more_recipes.even_more_recipes.workshop.coke_oven;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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
 * Registration of the Coke Oven line: the passive 3x3x3 Coke Oven (Bronze tier) and the 5x5x5 Compressed Coke Oven
 * (Steel tier), made of Coke Oven Bricks, a Controller and optional Valves (see {@link CokeOvenBlockEntity} and
 * {@link CokeOvenStructure}); Coke and Coke Blocks (a fuel and a steel ingredient); and Treated Wood
 * ({@link TreatedWood}).
 */
public final class CokeOvens {

    /** {@code createevenmorerecipes:coking}: one item baked into items and Creosote. */
    public static final WorkshopRecipeType COKING = WorkshopRecipeType.create("coking", CokingRecipe::new);

    // ---- Coke ---------------------------------------------------------------------------------------------------

    /** Burns for 3200 ticks (twice coal); the data map {@code furnace_fuels.json} gives the burn time. */
    public static final DeferredItem<Item> COKE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("coke");
    public static final DeferredBlock<Block> COKE_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("coke_block",
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 6f).sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> COKE_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COKE_BLOCK);

    // ---- The oven -----------------------------------------------------------------------------------------------

    public static final DeferredBlock<CokeOvenBricksBlock> BRICKS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "coke_oven_bricks", props -> new CokeOvenBricksBlock(props, false), shellProperties(false));
    public static final DeferredItem<BlockItem> BRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRICKS);
    public static final DeferredBlock<CokeOvenBricksBlock> COMPRESSED_BRICKS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_coke_oven_bricks", props -> new CokeOvenBricksBlock(props, true), shellProperties(true));
    public static final DeferredItem<BlockItem> COMPRESSED_BRICKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BRICKS);

    public static final Machine<CokeOvenControllerBlock, CokeOvenBlockEntity> CONTROLLER = WorkshopMachines.register(
        "coke_oven_controller", props -> new CokeOvenControllerBlock(props, false),
        (type, pos, state) -> new CokeOvenBlockEntity(type, pos, state, false),
        shellProperties(false).lightLevel(state -> state.getValue(CokeOvenControllerBlock.LIT) ? 13 : 0));
    public static final Machine<CokeOvenControllerBlock, CokeOvenBlockEntity> COMPRESSED_CONTROLLER = WorkshopMachines.register(
        "compressed_coke_oven_controller", props -> new CokeOvenControllerBlock(props, true),
        (type, pos, state) -> new CokeOvenBlockEntity(type, pos, state, true),
        shellProperties(true).lightLevel(state -> state.getValue(CokeOvenControllerBlock.LIT) ? 14 : 0));

    public static final Machine<CokeOvenValveBlock, CokeOvenValveBlockEntity> VALVE = WorkshopMachines.register(
        "coke_oven_valve", props -> new CokeOvenValveBlock(props, false),
        (type, pos, state) -> new CokeOvenValveBlockEntity(type, pos, state, false), shellProperties(false));
    public static final Machine<CokeOvenValveBlock, CokeOvenValveBlockEntity> COMPRESSED_VALVE = WorkshopMachines.register(
        "compressed_coke_oven_valve", props -> new CokeOvenValveBlock(props, true),
        (type, pos, state) -> new CokeOvenValveBlockEntity(type, pos, state, true), shellProperties(true));

    // ---- Display Source -----------------------------------------------------------------------------------------

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both ovens: a Display Link on a controller shows status, input and tanks. */
    public static final DeferredHolder<DisplaySource, CokeOvenDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("coke_oven", CokeOvenDisplaySource::new);

    static {
        for (Machine<?, ?> machine : List.of(CONTROLLER, COMPRESSED_CONTROLLER, VALVE, COMPRESSED_VALVE))
            WorkshopMachines.armPoint(machine.block().getId().getPath(), machine.block());
        TreatedWood.init();
    }

    private CokeOvens() {}

    private static BlockBehaviour.Properties shellProperties(boolean compressed) {
        return compressed
            ? BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.5f, 9f).sound(SoundType.DEEPSLATE_BRICKS)
            : BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3f, 6f).sound(SoundType.STONE);
    }

    public static DeferredBlock<CokeOvenBricksBlock> bricks(boolean compressed) {
        return compressed ? COMPRESSED_BRICKS : BRICKS;
    }

    public static Machine<CokeOvenControllerBlock, CokeOvenBlockEntity> controller(boolean compressed) {
        return compressed ? COMPRESSED_CONTROLLER : CONTROLLER;
    }

    public static Machine<CokeOvenValveBlock, CokeOvenValveBlockEntity> valve(boolean compressed) {
        return compressed ? COMPRESSED_VALVE : VALVE;
    }

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Workshop.register}: the Display Source register. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: Display Links read the controllers. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(CONTROLLER.block().get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CONTROLLER.block().get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<CokeOvenControllerBlock, CokeOvenBlockEntity> controller : List.of(CONTROLLER, COMPRESSED_CONTROLLER)) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, controller.type().get(), (be, side) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, controller.type().get(), (be, side) -> be.fluidHandler());
        }
        for (Machine<CokeOvenValveBlock, CokeOvenValveBlockEntity> valve : List.of(VALVE, COMPRESSED_VALVE)) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, valve.type().get(), (be, side) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, valve.type().get(), (be, side) -> be.fluidHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(BRICKS_ITEM.toStack());
        items.add(CONTROLLER.stack());
        items.add(VALVE.stack());
        items.add(COMPRESSED_BRICKS_ITEM.toStack());
        items.add(COMPRESSED_CONTROLLER.stack());
        items.add(COMPRESSED_VALVE.stack());
        items.add(COKE.toStack());
        items.add(COKE_BLOCK_ITEM.toStack());
        items.addAll(TreatedWood.tabItems());
        return items;
    }
}
