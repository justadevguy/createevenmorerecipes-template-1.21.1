package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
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
 * Millworks stage M1 Steam: the Vertical Boiler (a steam source of power 4 that needs no Create tank), the Steam Hammer
 * and the Steam Turbine, and the Compressed Steam Hammer and Turbine. The hammers and turbines are steam consumers
 * ({@link SteamConsumers}) that sit on a Create fluid tank or on the Vertical Boiler. See {@code guide/systems/millworks.md}.
 */
public final class SteamWorks {

    // ---- Vertical Boiler --------------------------------------------------------------------------------------

    public static final DeferredBlock<VerticalBoilerBlock> VERTICAL_BOILER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "vertical_boiler", VerticalBoilerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).sound(SoundType.METAL)
            .strength(3.5f, 6f).requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(VerticalBoilerBlock.LIT)
                && state.getValue(VerticalBoilerBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? 12 : 0));
    public static final DeferredItem<BlockItem> VERTICAL_BOILER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VERTICAL_BOILER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VerticalBoilerBlockEntity>> VERTICAL_BOILER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("vertical_boiler", () -> BlockEntityType.Builder.of(
            (pos, state) -> new VerticalBoilerBlockEntity(SteamWorks.VERTICAL_BOILER_BE.get(), pos, state),
            VERTICAL_BOILER.get()).build(null));

    // ---- Steam Hammer -----------------------------------------------------------------------------------------

    public static final DeferredBlock<SteamHammerBlock> STEAM_HAMMER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steam_hammer", p -> new SteamHammerBlock(p, false), metal(MapColor.COLOR_GRAY, 3.5f));
    public static final DeferredItem<BlockItem> STEAM_HAMMER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEAM_HAMMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamHammerBlockEntity>> STEAM_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steam_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteamHammerBlockEntity(SteamWorks.STEAM_HAMMER_BE.get(), pos, state, false),
            STEAM_HAMMER.get()).build(null));

    public static final DeferredBlock<SteamHammerBlock> COMPRESSED_STEAM_HAMMER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_steam_hammer", p -> new SteamHammerBlock(p, true), metal(MapColor.COLOR_ORANGE, 5f));
    public static final DeferredItem<BlockItem> COMPRESSED_STEAM_HAMMER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_STEAM_HAMMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamHammerBlockEntity>> COMPRESSED_STEAM_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_steam_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteamHammerBlockEntity(SteamWorks.COMPRESSED_STEAM_HAMMER_BE.get(), pos, state, true),
            COMPRESSED_STEAM_HAMMER.get()).build(null));

    // ---- Steam Turbine ----------------------------------------------------------------------------------------

    public static final DeferredBlock<SteamTurbineBlock> STEAM_TURBINE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steam_turbine", p -> new SteamTurbineBlock(p, false), metal(MapColor.COLOR_GRAY, 4f));
    public static final DeferredItem<BlockItem> STEAM_TURBINE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEAM_TURBINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steam_turbine", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteamTurbineBlockEntity(SteamWorks.STEAM_TURBINE_BE.get(), pos, state, false),
            STEAM_TURBINE.get()).build(null));

    public static final DeferredBlock<SteamTurbineBlock> COMPRESSED_STEAM_TURBINE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_steam_turbine", p -> new SteamTurbineBlock(p, true), metal(MapColor.COLOR_ORANGE, 5f));
    public static final DeferredItem<BlockItem> COMPRESSED_STEAM_TURBINE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_STEAM_TURBINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> COMPRESSED_STEAM_TURBINE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_steam_turbine", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteamTurbineBlockEntity(SteamWorks.COMPRESSED_STEAM_TURBINE_BE.get(), pos, state, true),
            COMPRESSED_STEAM_TURBINE.get()).build(null));

    // ---- Display Source ---------------------------------------------------------------------------------------

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, SteamConsumerDisplaySource> STEAM_CONSUMER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("steam_consumer", SteamConsumerDisplaySource::new);

    private SteamWorks() {}

    private static BlockBehaviour.Properties metal(MapColor colour, float strength) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(colour).sound(SoundType.METAL)
            .strength(strength, 6f).requiresCorrectToolForDrops().noOcclusion();
    }

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        for (var consumer : List.of(STEAM_HAMMER, COMPRESSED_STEAM_HAMMER, STEAM_TURBINE, COMPRESSED_STEAM_TURBINE))
            SteamConsumers.register(consumer);
        SteamConsumers.registerSource(VERTICAL_BOILER, VerticalBoilerBlockEntity::powerFor);

        // Turbines: capacity per RPM at the boiler's top power (the real value follows the power, see the block entity).
        double perRpm = SteamTurbineBlockEntity.CAPACITY_PER_POWER * SteamTurbineBlockEntity.MAX_POWER;
        BlockStressValues.CAPACITIES.register(STEAM_TURBINE.get(), () -> perRpm);
        BlockStressValues.CAPACITIES.register(COMPRESSED_STEAM_TURBINE.get(), () -> perRpm);
        BlockStressValues.RPM.register(STEAM_TURBINE.get(), new BlockStressValues.GeneratedRpm(SteamTurbineBlockEntity.RPM, true));
        BlockStressValues.RPM.register(COMPRESSED_STEAM_TURBINE.get(),
            new BlockStressValues.GeneratedRpm(SteamTurbineBlockEntity.COMPRESSED_RPM, true));

        for (var block : List.of(STEAM_HAMMER, COMPRESSED_STEAM_HAMMER, STEAM_TURBINE, COMPRESSED_STEAM_TURBINE))
            DisplaySource.BY_BLOCK.add(block.get(), STEAM_CONSUMER_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VERTICAL_BOILER_BE.get(), (be, side) -> be.itemHandler());
        // Water by pipe from any side but the top.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VERTICAL_BOILER_BE.get(),
            (be, side) -> side == Direction.UP ? null : be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(VERTICAL_BOILER_ITEM.toStack(), STEAM_HAMMER_ITEM.toStack(), COMPRESSED_STEAM_HAMMER_ITEM.toStack(),
            STEAM_TURBINE_ITEM.toStack(), COMPRESSED_STEAM_TURBINE_ITEM.toStack());
    }
}
