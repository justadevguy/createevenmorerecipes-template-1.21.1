package com.more_recipes.even_more_recipes.oilworks.sources;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks;
import com.more_recipes.even_more_recipes.oilworks.OilWorksConfig;
import com.more_recipes.even_more_recipes.oilworks.gaswell.GasWellheadBlock;
import com.more_recipes.even_more_recipes.oilworks.gaswell.GasWellheadBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.gaswell.GasWellheadDisplaySource;
import com.more_recipes.even_more_recipes.oilworks.offshore.OffshoreWellheadBlock;
import com.more_recipes.even_more_recipes.oilworks.offshore.OffshoreWellheadBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.offshore.OilBoomBlock;
import com.more_recipes.even_more_recipes.oilworks.offshore.OilSkimmerBlock;
import com.more_recipes.even_more_recipes.oilworks.offshore.OilSkimmerBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.offshore.PlatformDeckBlock;
import com.more_recipes.even_more_recipes.oilworks.offshore.PlatformRiserBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.level.block.ColoredFallingBlock;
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
 * Oil Works S2, sources and logistics: the Gas Wellhead, Tar Sand, the Offshore Platform (riser, deck, Offshore Wellhead),
 * the Oil Boom and the Oil Skimmer. The deposit extension (gas pocket, heavy flag) is in {@code fluids/crude/OilDeposit}.
 * See {@code guide/systems/oilworks.md}, "S2 as built".
 */
public final class OilSources {

    private static BlockBehaviour.Properties castIron() {
        return WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties steel() {
        return WorkshopMachines.properties(MapColor.METAL).strength(5.0f, 9.0f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    // Gas Wellhead and Offshore Wellhead
    public static final Machine<GasWellheadBlock, GasWellheadBlockEntity> GAS_WELLHEAD = WorkshopMachines.register(
        "gas_wellhead", GasWellheadBlock::new, GasWellheadBlockEntity::new, castIron());
    public static final Machine<OffshoreWellheadBlock, OffshoreWellheadBlockEntity> OFFSHORE_WELLHEAD = WorkshopMachines.register(
        "offshore_wellhead", OffshoreWellheadBlock::new, OffshoreWellheadBlockEntity::new, steel());

    // Tar Sand: falls like sand, dug with a shovel
    public static final DeferredBlock<ColoredFallingBlock> TAR_SAND = CreateEvenMoreRecipes.BLOCKS.registerBlock("tar_sand",
        p -> new ColoredFallingBlock(new ColorRGBA(0x2E2418), p), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
            .strength(0.6f).sound(SoundType.SAND));
    public static final DeferredItem<BlockItem> TAR_SAND_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TAR_SAND);

    // Platform parts
    public static final DeferredBlock<PlatformRiserBlock> PLATFORM_RISER = CreateEvenMoreRecipes.BLOCKS.registerBlock("platform_riser",
        PlatformRiserBlock::new, castIron().noOcclusion());
    public static final DeferredItem<BlockItem> PLATFORM_RISER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PLATFORM_RISER);
    public static final DeferredBlock<PlatformDeckBlock> PLATFORM_DECK = CreateEvenMoreRecipes.BLOCKS.registerBlock("platform_deck",
        PlatformDeckBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0f, 8.0f)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> PLATFORM_DECK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PLATFORM_DECK);

    // Oil Boom and Oil Skimmer: float on water (placed with a click on the water surface, like a lily pad)
    public static final DeferredBlock<OilBoomBlock> OIL_BOOM = CreateEvenMoreRecipes.BLOCKS.registerBlock("oil_boom",
        OilBoomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.8f).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredItem<Item> OIL_BOOM_ITEM = CreateEvenMoreRecipes.ITEMS.register("oil_boom",
        () -> new PlaceOnWaterBlockItem(OIL_BOOM.get(), new Item.Properties()));
    public static final DeferredBlock<OilSkimmerBlock> OIL_SKIMMER = CreateEvenMoreRecipes.BLOCKS.registerBlock("oil_skimmer",
        OilSkimmerBlock::new, castIron());
    public static final DeferredItem<Item> OIL_SKIMMER_ITEM = CreateEvenMoreRecipes.ITEMS.register("oil_skimmer",
        () -> new PlaceOnWaterBlockItem(OIL_SKIMMER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilSkimmerBlockEntity>> OIL_SKIMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("oil_skimmer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OilSkimmerBlockEntity(OilSources.OIL_SKIMMER_BE.get(), pos, state), OIL_SKIMMER.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, GasWellheadDisplaySource> GAS_WELLHEAD_DISPLAY =
        DISPLAY_SOURCES.register("gas_wellhead", GasWellheadDisplaySource::new);

    private OilSources() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        OilWorksConfig.register();
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(OIL_SKIMMER, OilSkimmerBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(GAS_WELLHEAD.block().get(), GAS_WELLHEAD_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(OFFSHORE_WELLHEAD.block().get(), CrudeWorks.WELLHEAD_DISPLAY.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GAS_WELLHEAD.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, OFFSHORE_WELLHEAD.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, OIL_SKIMMER_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(GAS_WELLHEAD.stack(), OFFSHORE_WELLHEAD.stack(), new ItemStack(PLATFORM_RISER_ITEM.get()),
            new ItemStack(PLATFORM_DECK_ITEM.get()), new ItemStack(OIL_BOOM_ITEM.get()), new ItemStack(OIL_SKIMMER_ITEM.get()),
            new ItemStack(TAR_SAND_ITEM.get()));
    }
}
