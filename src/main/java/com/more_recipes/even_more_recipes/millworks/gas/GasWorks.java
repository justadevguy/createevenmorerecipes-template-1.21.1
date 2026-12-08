package com.more_recipes.even_more_recipes.millworks.gas;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks stage M2, Gas and Fire: the Gas Lamp and Gas Street Light (they burn {@code #createevenmorerecipes:lamp_gases}
 * from pipes), the Gasometer (a gas holder column), the Brazier (a fuel-burning heat source) and the Coal Bunker (a fuel
 * store that feeds the block below). See {@code guide/systems/millworks.md}.
 */
public final class GasWorks {

    /** Gases the lamps and the Gasometer accept (Coke Oven Gas, Fuel Gas, Biogas). */
    public static final TagKey<Fluid> LAMP_GASES = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "lamp_gases"));
    /** Blocks the Smoke Detector also watches ({@link #isSmoking}). */
    public static final TagKey<Block> DETECTOR_SMOKE_SOURCES = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "detector_smoke_sources"));

    private static BlockBehaviour.Properties castIron() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0f, 6.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<GasLampBlock> GAS_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "gas_lamp", GasLampBlock::new, castIron().noOcclusion().strength(3.0f, 6.0f)
            .lightLevel(state -> state.getValue(GasLampBlock.LIT) ? 15 : 0));
    public static final DeferredBlock<GasStreetLightBlock> GAS_STREET_LIGHT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "gas_street_light", GasStreetLightBlock::new, castIron().noOcclusion().strength(3.0f, 6.0f)
            .lightLevel(state -> state.getValue(GasStreetLightBlock.LIT) && state.getValue(GasStreetLightBlock.PART)
                == GasStreetLightBlock.Part.TOP ? 15 : 0));
    public static final DeferredBlock<GasometerBlock> GASOMETER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "gasometer", GasometerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(5.0f, 6.0f)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<BrazierBlock> BRAZIER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "brazier", BrazierBlock::new, castIron().noOcclusion().lightLevel(state -> BrazierBlock.isLit(state) ? 14 : 0));
    public static final DeferredBlock<CoalBunkerBlock> COAL_BUNKER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "coal_bunker", CoalBunkerBlock::new, castIron());

    public static final DeferredItem<BlockItem> GAS_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAS_LAMP);
    public static final DeferredItem<BlockItem> GAS_STREET_LIGHT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAS_STREET_LIGHT);
    public static final DeferredItem<BlockItem> GASOMETER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GASOMETER);
    public static final DeferredItem<BlockItem> BRAZIER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRAZIER);
    public static final DeferredItem<BlockItem> COAL_BUNKER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COAL_BUNKER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasLampBlockEntity>> GAS_LAMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gas_lamp", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasLampBlockEntity(GasWorks.GAS_LAMP_BE.get(), pos, state), GAS_LAMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasLampBlockEntity>> GAS_STREET_LIGHT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gas_street_light", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasLampBlockEntity(GasWorks.GAS_STREET_LIGHT_BE.get(), pos, state), GAS_STREET_LIGHT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasometerBlockEntity>> GASOMETER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gasometer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasometerBlockEntity(GasWorks.GASOMETER_BE.get(), pos, state), GASOMETER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrazierBlockEntity>> BRAZIER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("brazier", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BrazierBlockEntity(GasWorks.BRAZIER_BE.get(), pos, state), BRAZIER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalBunkerBlockEntity>> COAL_BUNKER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("coal_bunker", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CoalBunkerBlockEntity(GasWorks.COAL_BUNKER_BE.get(), pos, state), COAL_BUNKER.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, GasometerDisplaySource> GASOMETER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("gasometer", GasometerDisplaySource::new);

    private GasWorks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: the Brazier heats a boiler like a Kindled Blaze Burner; the Gasometer's Display Source. */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(BRAZIER.get(), (level, pos, state) -> BrazierBlock.isLit(state) ? 1 : BoilerHeater.NO_HEAT);
        DisplaySource.BY_BLOCK.add(GASOMETER.get(), GASOMETER_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GAS_LAMP_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GAS_STREET_LIGHT_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GASOMETER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BRAZIER_BE.get(), (be, side) -> be.automationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COAL_BUNKER_BE.get(), (be, side) -> be.itemHandler());
    }

    /**
     * Whether a block in {@link #DETECTOR_SMOKE_SOURCES} is giving off smoke right now: a Gas Lamp that leaks or a burning
     * Brazier. Called by the Smoke Detector's scan.
     */
    public static boolean isSmoking(BlockState state) {
        if (!state.is(DETECTOR_SMOKE_SOURCES))
            return false;
        if (state.hasProperty(GasLampBlock.LEAKING) && state.getValue(GasLampBlock.LEAKING))
            return true;
        return state.is(BRAZIER.get()) && BrazierBlock.isLit(state);
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(GAS_LAMP_ITEM.get()), new ItemStack(GAS_STREET_LIGHT_ITEM.get()),
            new ItemStack(GASOMETER_ITEM.get()), new ItemStack(BRAZIER_ITEM.get()), new ItemStack(COAL_BUNKER_ITEM.get()));
    }
}
