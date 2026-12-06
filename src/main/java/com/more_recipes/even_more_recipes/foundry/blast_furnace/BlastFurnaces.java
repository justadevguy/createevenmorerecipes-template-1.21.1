package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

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
 * Registration of the Blast Furnace line (Foundry stage F5): the 3x3x4 Blast Furnace and the 5x5x6 Compressed Blast
 * Furnace (Steel tier), made of firebrick shell blocks (tags, registered by the materials stage), a Controller, Tuyeres
 * (air in: Bellows, Hot Blast Stove) and Taps (molten metal and items out). See {@link BlastFurnaceBlockEntity} and
 * {@link BlastFurnaceStructure}; guide: {@code guide/systems/foundry.md}.
 */
public final class BlastFurnaces {

    /** {@code createevenmorerecipes:blast_smelting}: items and a minimum temperature in, items and molten metal out. */
    public static final WorkshopRecipeType BLAST_SMELTING = WorkshopRecipeType.create("blast_smelting", BlastSmeltingRecipe.Serializer::new);

    public static final Machine<BlastFurnaceControllerBlock, BlastFurnaceBlockEntity> CONTROLLER = WorkshopMachines.register(
        "blast_furnace_controller", props -> new BlastFurnaceControllerBlock(props, false),
        (type, pos, state) -> new BlastFurnaceBlockEntity(type, pos, state, false),
        shell(false).lightLevel(state -> state.getValue(BlastFurnaceControllerBlock.LIT) ? 13 : 0));
    public static final Machine<BlastFurnaceControllerBlock, BlastFurnaceBlockEntity> COMPRESSED_CONTROLLER = WorkshopMachines.register(
        "compressed_blast_furnace_controller", props -> new BlastFurnaceControllerBlock(props, true),
        (type, pos, state) -> new BlastFurnaceBlockEntity(type, pos, state, true),
        shell(true).lightLevel(state -> state.getValue(BlastFurnaceControllerBlock.LIT) ? 14 : 0));

    /** Shared by both sizes; {@code noOcclusion} for the protruding nozzle. */
    public static final Machine<BlastFurnacePartBlock, TuyereBlockEntity> TUYERE = WorkshopMachines.register(
        "blast_furnace_tuyere", props -> new BlastFurnacePartBlock(props, false), TuyereBlockEntity::new,
        shell(false).noOcclusion());
    public static final Machine<BlastFurnacePartBlock, TapBlockEntity> TAP = WorkshopMachines.register(
        "blast_furnace_tap", props -> new BlastFurnacePartBlock(props, true), TapBlockEntity::new,
        shell(false).noOcclusion());

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both furnaces. */
    public static final DeferredHolder<DisplaySource, BlastFurnaceDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("blast_furnace", BlastFurnaceDisplaySource::new);

    static {
        WorkshopMachines.armPoint("blast_furnace_controller", CONTROLLER.block());
        WorkshopMachines.armPoint("compressed_blast_furnace_controller", COMPRESSED_CONTROLLER.block());
        WorkshopMachines.armPoint("blast_furnace_tap", TAP.block());
    }

    private BlastFurnaces() {}

    private static BlockBehaviour.Properties shell(boolean compressed) {
        return compressed
            ? BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.5f, 9f).sound(SoundType.DEEPSLATE_BRICKS)
            : BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(3f, 6f).sound(SoundType.STONE);
    }

    public static Machine<BlastFurnaceControllerBlock, BlastFurnaceBlockEntity> controller(boolean compressed) {
        return compressed ? COMPRESSED_CONTROLLER : CONTROLLER;
    }

    /** Called from {@code Foundry.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Foundry.register}: the Display Source register. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: Display Links read the controllers. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(CONTROLLER.block().get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CONTROLLER.block().get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<BlastFurnaceControllerBlock, BlastFurnaceBlockEntity> controller : List.of(CONTROLLER, COMPRESSED_CONTROLLER))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, controller.type().get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TAP.type().get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TAP.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CONTROLLER.stack(), TUYERE.stack(), TAP.stack(), COMPRESSED_CONTROLLER.stack());
    }
}
