package com.more_recipes.even_more_recipes.gasworks;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;
import com.more_recipes.even_more_recipes.gasworks.acetylene.Acetylene;
import com.more_recipes.even_more_recipes.gasworks.isomeriser.IsomerisationUnitBlockEntity;
import com.more_recipes.even_more_recipes.gasworks.carbonblack.CarbonBlackFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.gasworks.dehydrator.GasDehydratorBlockEntity;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureBoosterBlock;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureBoosterBlockEntity;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.more_recipes.even_more_recipes.gasworks.spray.AerosolCannerBlock;
import com.more_recipes.even_more_recipes.gasworks.spray.AerosolCannerBlockEntity;
import com.more_recipes.even_more_recipes.gasworks.spray.SprayCanItem;
import com.more_recipes.even_more_recipes.gasworks.stove.CampStoveBlock;
import com.more_recipes.even_more_recipes.gasworks.stove.CampStoveBlockEntity;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of the Gas Expansion (see {@code guide/systems/gas-expansion.md}): the three Pressure Boosters, the Gas
 * Dehydrator, the Isomerisation Unit and the Carbon Black Furnace. A sub-holder of {@code FluidExpansion}.
 */
public final class Gasworks {

    public static final DeferredBlock<PressureBoosterBlock> BRONZE_BOOSTER = booster("bronze_pressure_booster",
        PressureLevel.PRESSURISED, 32, MapColor.COLOR_ORANGE);
    public static final DeferredBlock<PressureBoosterBlock> STEEL_BOOSTER = booster("steel_pressure_booster",
        PressureLevel.HIGH, 64, MapColor.COLOR_GRAY);
    public static final DeferredBlock<PressureBoosterBlock> TITANIUM_BOOSTER = booster("titanium_pressure_booster",
        PressureLevel.EXTREME, 128, MapColor.COLOR_LIGHT_GRAY);

    public static final DeferredItem<BlockItem> BRONZE_BOOSTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRONZE_BOOSTER);
    public static final DeferredItem<BlockItem> STEEL_BOOSTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_BOOSTER);
    public static final DeferredItem<BlockItem> TITANIUM_BOOSTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TITANIUM_BOOSTER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PressureBoosterBlockEntity>> BOOSTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pressure_booster", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PressureBoosterBlockEntity(Gasworks.BOOSTER_BE.get(), pos, state),
            BRONZE_BOOSTER.get(), STEEL_BOOSTER.get(), TITANIUM_BOOSTER.get()).build(null));

    public static final DeferredBlock<ChemBlock<GasDehydratorBlockEntity>> DEHYDRATOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("gas_dehydrator",
            props -> new ChemBlock<>(props, GasDehydratorBlockEntity.class, () -> Gasworks.DEHYDRATOR_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> DEHYDRATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DEHYDRATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasDehydratorBlockEntity>> DEHYDRATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gas_dehydrator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasDehydratorBlockEntity(Gasworks.DEHYDRATOR_BE.get(), pos, state), DEHYDRATOR.get()).build(null));

    public static final DeferredBlock<ChemBlock<IsomerisationUnitBlockEntity>> ISOMERISER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("isomerisation_unit",
            props -> new ChemBlock<>(props, IsomerisationUnitBlockEntity.class, () -> Gasworks.ISOMERISER_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ISOMERISER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ISOMERISER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IsomerisationUnitBlockEntity>> ISOMERISER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("isomerisation_unit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new IsomerisationUnitBlockEntity(Gasworks.ISOMERISER_BE.get(), pos, state), ISOMERISER.get()).build(null));

    public static final DeferredBlock<ChemBlock<CarbonBlackFurnaceBlockEntity>> CARBON_FURNACE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("carbon_black_furnace",
            props -> new ChemBlock<>(props, CarbonBlackFurnaceBlockEntity.class, () -> Gasworks.CARBON_FURNACE_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> CARBON_FURNACE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CARBON_FURNACE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CarbonBlackFurnaceBlockEntity>> CARBON_FURNACE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("carbon_black_furnace", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CarbonBlackFurnaceBlockEntity(Gasworks.CARBON_FURNACE_BE.get(), pos, state), CARBON_FURNACE.get()).build(null));

    public static final DeferredBlock<CampStoveBlock> STOVE = CreateEvenMoreRecipes.BLOCKS.registerBlock("camp_stove", CampStoveBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> STOVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STOVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CampStoveBlockEntity>> STOVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("camp_stove", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CampStoveBlockEntity(Gasworks.STOVE_BE.get(), pos, state), STOVE.get()).build(null));

    public static final DeferredBlock<AerosolCannerBlock> CANNER = CreateEvenMoreRecipes.BLOCKS.registerBlock("aerosol_canner", AerosolCannerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> CANNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CANNER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AerosolCannerBlockEntity>> CANNER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("aerosol_canner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AerosolCannerBlockEntity(Gasworks.CANNER_BE.get(), pos, state), CANNER.get()).build(null));

    public static final DeferredItem<SprayCanItem> SPRAY_CAN = CreateEvenMoreRecipes.ITEMS.registerItem("spray_can",
        SprayCanItem::new, new Item.Properties().stacksTo(1));

    private Gasworks() {}

    private static DeferredBlock<PressureBoosterBlock> booster(String id, PressureLevel level, int minRpm, MapColor colour) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new PressureBoosterBlock(props, level, minRpm),
            BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    }

    /** Mod constructor: loading the class registers everything. */
    public static void init() {
        Acetylene.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: the boosters' stress (8, 16 and 32 SU per RPM). */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BRONZE_BOOSTER.get(), () -> 8d);
        BlockStressValues.IMPACTS.register(STEEL_BOOSTER.get(), () -> 16d);
        BlockStressValues.IMPACTS.register(TITANIUM_BOOSTER.get(), () -> 32d);
        GasFuels.register();
        Acetylene.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Acetylene.registerCapabilities(event);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DEHYDRATOR_BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DEHYDRATOR_BE.get(), (be, side) -> be.core().itemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ISOMERISER_BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ISOMERISER_BE.get(), (be, side) -> be.core().itemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CARBON_FURNACE_BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CARBON_FURNACE_BE.get(), (be, side) -> be.core().itemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STOVE_BE.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CANNER_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        java.util.List<ItemStack> out = new java.util.ArrayList<>(List.of(BRONZE_BOOSTER_ITEM.toStack(), STEEL_BOOSTER_ITEM.toStack(), TITANIUM_BOOSTER_ITEM.toStack(),
            DEHYDRATOR_ITEM.toStack(),
            ISOMERISER_ITEM.toStack(), CARBON_FURNACE_ITEM.toStack(),
            STOVE_ITEM.toStack(), CANNER_ITEM.toStack(), SPRAY_CAN.toStack()));
        out.addAll(Acetylene.tabItems());
        return out;
    }
}
