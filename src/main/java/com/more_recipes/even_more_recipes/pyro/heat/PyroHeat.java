package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Pyro chat 6, Burners & Heat (guide {@code guide/systems/pyro.md}): Pellet Burner (Fire), Gas Burner and Oil Burner (Combustion),
 * Heat Conduit + Heat Vent (Fire), Storage Heater (Combustion) and Burner Gauge (ungated). Hooked from {@code Pyro} with one line per
 * method. Numbers live in {@link BurnerKind}, {@link HeatConduits}, {@link StorageHeaterBlockEntity} and
 * {@code tools/pyro/gen_pyro_chat6.py}: change them together.
 */
public final class PyroHeat {

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<BurnerBlock> PELLET_BURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock("pellet_burner",
        p -> new BurnerBlock(p, BurnerKind.PELLET), metal(MapColor.STONE).sound(SoundType.STONE).lightLevel(BurnerBlock::light));
    public static final DeferredBlock<BurnerBlock> GAS_BURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock("gas_burner",
        p -> new BurnerBlock(p, BurnerKind.GAS), metal(MapColor.COLOR_LIGHT_BLUE).lightLevel(BurnerBlock::light));
    public static final DeferredBlock<BurnerBlock> OIL_BURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock("oil_burner",
        p -> new BurnerBlock(p, BurnerKind.OIL), metal(MapColor.COLOR_BLACK).lightLevel(BurnerBlock::light));
    public static final DeferredBlock<HeatConduitBlock> HEAT_CONDUIT = CreateEvenMoreRecipes.BLOCKS.registerBlock("heat_conduit",
        HeatConduitBlock::new, metal(MapColor.COLOR_ORANGE).strength(2f, 6f).noOcclusion());
    public static final DeferredBlock<HeatVentBlock> HEAT_VENT = CreateEvenMoreRecipes.BLOCKS.registerBlock("heat_vent",
        HeatVentBlock::new, metal(MapColor.METAL).noOcclusion().lightLevel(HeatVentBlock::light));
    public static final DeferredBlock<StorageHeaterBlock> STORAGE_HEATER = CreateEvenMoreRecipes.BLOCKS.registerBlock("storage_heater",
        StorageHeaterBlock::new, metal(MapColor.COLOR_GRAY).lightLevel(s -> s.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED ? 7 : 0));
    public static final DeferredBlock<BurnerGaugeBlock> BURNER_GAUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock("burner_gauge",
        BurnerGaugeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1f).sound(SoundType.COPPER)
            .noOcclusion().noCollission());

    private static final List<DeferredBlock<BurnerBlock>> TWINS = new ArrayList<>();

    static {
        for (BurnerKind kind : BurnerKind.values())
            TWINS.add(CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_" + kind.id(), p -> new BurnerBlock(p, kind, true),
                metal(MapColor.COLOR_BROWN).lightLevel(BurnerBlock::light)));
    }

    private static final List<DeferredItem<BlockItem>> TWIN_ITEMS =
        TWINS.stream().map(CreateEvenMoreRecipes.ITEMS::registerSimpleBlockItem).toList();

    public static final DeferredItem<BlockItem> PELLET_BURNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PELLET_BURNER);
    public static final DeferredItem<BlockItem> GAS_BURNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAS_BURNER);
    public static final DeferredItem<BlockItem> OIL_BURNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OIL_BURNER);
    public static final DeferredItem<BlockItem> HEAT_CONDUIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_CONDUIT);
    public static final DeferredItem<BlockItem> HEAT_VENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_VENT);
    public static final DeferredItem<BlockItem> STORAGE_HEATER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STORAGE_HEATER);
    public static final DeferredItem<BlockItem> BURNER_GAUGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BURNER_GAUGE);

    /** One block entity type for the three burners (the kind comes from the block). */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BurnerBlockEntity>> BURNER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pyro_burner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BurnerBlockEntity(PyroHeat.BURNER_BE.get(), pos, state),
            java.util.stream.Stream.concat(java.util.stream.Stream.of(PELLET_BURNER, GAS_BURNER, OIL_BURNER), TWINS.stream())
                .map(DeferredBlock::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatVentBlockEntity>> VENT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("heat_vent", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HeatVentBlockEntity(PyroHeat.VENT_BE.get(), pos, state), HEAT_VENT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageHeaterBlockEntity>> STORAGE_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("storage_heater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StorageHeaterBlockEntity(PyroHeat.STORAGE_HEATER_BE.get(), pos, state), STORAGE_HEATER.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, BurnerGaugeDisplaySource> GAUGE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("burner_gauge", BurnerGaugeDisplaySource::new);

    private PyroHeat() {}

    /** Called from {@code Pyro.register(modEventBus)}: the Display Source registry. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Called from {@code Pyro.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Kindled 1, Seething 2, smouldering passive, else none: what a boiler reads from our heaters (like a Blaze Burner). */
    public static float boilerHeat(BlockState state) {
        return switch (state.getValue(BlazeBurnerBlock.HEAT_LEVEL)) {
            case SEETHING -> 2;
            case KINDLED -> 1;
            case SMOULDERING -> BoilerHeater.PASSIVE_HEAT;
            default -> BoilerHeater.NO_HEAT;
        };
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: boiler heaters and the gauge's Display Source. */
    public static void commonSetup() {
        for (DeferredBlock<? extends Block> block : List.of(PELLET_BURNER, GAS_BURNER, OIL_BURNER, HEAT_VENT, STORAGE_HEATER))
            BoilerHeater.REGISTRY.register(block.get(), (level, pos, state) -> boilerHeat(state));
        for (DeferredBlock<BurnerBlock> twin : TWINS)
            BoilerHeater.REGISTRY.register(twin.get(), (level, pos, state) -> boilerHeat(state));
        DisplaySource.BY_BLOCK.add(BURNER_GAUGE.get(), GAUGE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BURNER_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BURNER_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : List.of(PELLET_BURNER_ITEM, GAS_BURNER_ITEM, OIL_BURNER_ITEM, HEAT_CONDUIT_ITEM, HEAT_VENT_ITEM,
            STORAGE_HEATER_ITEM, BURNER_GAUGE_ITEM))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : TWIN_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
