package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlock;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlockEntity;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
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

/**
 * Stage X6 of Fluid Expansion II: Hydraulics. Hydraulic Lines carry the pressure of Hydraulic Power Units to Hydraulic
 * Motors (shaft power, anywhere the lines reach), Hydrostatic Presses (3x / 6x pressing speed) and Accumulators (keep
 * the pressure up when the drive stops). Loading this class registers the blocks, items and block entity types; the
 * rules are in {@link HydraulicNetwork}. Guide: {@code guide/systems/fluid-expansion-2.md}, "X6 as built".
 */
public final class Hydraulics {

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<HydraulicLineBlock> LINE = BLOCKS.registerBlock("hydraulic_line",
        p -> new HydraulicLineBlock(p, HydraulicTier.CAST_IRON), metal(MapColor.COLOR_GRAY));
    public static final DeferredBlock<HydraulicLineBlock> STEEL_LINE = BLOCKS.registerBlock("steel_hydraulic_line",
        p -> new HydraulicLineBlock(p, HydraulicTier.STEEL), metal(MapColor.METAL));
    public static final DeferredItem<BlockItem> LINE_ITEM = ITEMS.registerSimpleBlockItem(LINE);
    public static final DeferredItem<BlockItem> STEEL_LINE_ITEM = ITEMS.registerSimpleBlockItem(STEEL_LINE);

    public static final DeferredBlock<PowerUnitBlock> POWER_UNIT = BLOCKS.registerBlock("hydraulic_power_unit",
        p -> new PowerUnitBlock(p, HydraulicTier.CAST_IRON), metal(MapColor.COLOR_GRAY));
    public static final DeferredBlock<PowerUnitBlock> STEEL_POWER_UNIT = BLOCKS.registerBlock("steel_hydraulic_power_unit",
        p -> new PowerUnitBlock(p, HydraulicTier.STEEL), metal(MapColor.METAL));
    public static final DeferredItem<BlockItem> POWER_UNIT_ITEM = ITEMS.registerSimpleBlockItem(POWER_UNIT);
    public static final DeferredItem<BlockItem> STEEL_POWER_UNIT_ITEM = ITEMS.registerSimpleBlockItem(STEEL_POWER_UNIT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerUnitBlockEntity>> POWER_UNIT_BE =
        BLOCK_ENTITY_TYPES.register("hydraulic_power_unit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PowerUnitBlockEntity(Hydraulics.POWER_UNIT_BE.get(), pos, state),
            POWER_UNIT.get(), STEEL_POWER_UNIT.get()).build(null));

    public static final DeferredBlock<MotorBlock> MOTOR = BLOCKS.registerBlock("hydraulic_motor",
        p -> new MotorBlock(p, HydraulicTier.CAST_IRON), metal(MapColor.COLOR_GRAY));
    public static final DeferredBlock<MotorBlock> STEEL_MOTOR = BLOCKS.registerBlock("steel_hydraulic_motor",
        p -> new MotorBlock(p, HydraulicTier.STEEL), metal(MapColor.METAL));
    public static final DeferredItem<BlockItem> MOTOR_ITEM = ITEMS.registerSimpleBlockItem(MOTOR);
    public static final DeferredItem<BlockItem> STEEL_MOTOR_ITEM = ITEMS.registerSimpleBlockItem(STEEL_MOTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MotorBlockEntity>> MOTOR_BE =
        BLOCK_ENTITY_TYPES.register("hydraulic_motor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MotorBlockEntity(Hydraulics.MOTOR_BE.get(), pos, state),
            MOTOR.get(), STEEL_MOTOR.get()).build(null));

    public static final DeferredBlock<AccumulatorBlock> ACCUMULATOR = BLOCKS.registerBlock("hydraulic_accumulator",
        AccumulatorBlock::new, metal(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> ACCUMULATOR_ITEM = ITEMS.registerSimpleBlockItem(ACCUMULATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AccumulatorBlockEntity>> ACCUMULATOR_BE =
        BLOCK_ENTITY_TYPES.register("hydraulic_accumulator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AccumulatorBlockEntity(Hydraulics.ACCUMULATOR_BE.get(), pos, state),
            ACCUMULATOR.get()).build(null));

    /** Pressing speed multipliers of the two presses. */
    public static final int PRESS_MULTIPLIER = 3;
    public static final int COMPRESSED_PRESS_MULTIPLIER = 6;
    /** Supercompressed Hydrostatic Press: 1.5x the Compressed one (supercompressed/). */
    public static final int SUPER_PRESS_MULTIPLIER = 9;

    public static final DeferredBlock<HydrostaticPressBlock> PRESS = BLOCKS.registerBlock("hydrostatic_press",
        p -> new HydrostaticPressBlock(p, PRESS_MULTIPLIER), metal(MapColor.METAL));
    public static final DeferredBlock<HydrostaticPressBlock> COMPRESSED_PRESS = BLOCKS.registerBlock("compressed_hydrostatic_press",
        p -> new HydrostaticPressBlock(p, COMPRESSED_PRESS_MULTIPLIER), metal(MapColor.METAL));
    public static final DeferredBlock<HydrostaticPressBlock> SUPER_PRESS = BLOCKS.registerBlock("supercompressed_hydrostatic_press",
        p -> new HydrostaticPressBlock(p, SUPER_PRESS_MULTIPLIER), metal(MapColor.METAL));
    public static final DeferredItem<BlockItem> SUPER_PRESS_ITEM = ITEMS.registerSimpleBlockItem(SUPER_PRESS);
    public static final DeferredItem<BlockItem> PRESS_ITEM = ITEMS.registerSimpleBlockItem(PRESS);
    public static final DeferredItem<BlockItem> COMPRESSED_PRESS_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_PRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydrostaticPressBlockEntity>> PRESS_BE =
        BLOCK_ENTITY_TYPES.register("hydrostatic_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HydrostaticPressBlockEntity(Hydraulics.PRESS_BE.get(), pos, state),
            PRESS.get(), COMPRESSED_PRESS.get(), SUPER_PRESS.get()).build(null));

    private Hydraulics() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static final net.neoforged.neoforge.registries.DeferredRegister<com.simibubi.create.api.behaviour.display.DisplaySource> DISPLAY_SOURCES =
        net.neoforged.neoforge.registries.DeferredRegister.create(com.simibubi.create.api.registry.CreateRegistries.DISPLAY_SOURCE,
            com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<com.simibubi.create.api.behaviour.display.DisplaySource, PowerUnitDisplaySource> POWER_UNIT_SOURCE =
        DISPLAY_SOURCES.register("hydraulic_power_unit", PowerUnitDisplaySource::new);

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        HydraulicNetworks.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: the stress numbers Create's tooltips and the stressometer read. */
    public static void commonSetup() {
        com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(POWER_UNIT.get(), POWER_UNIT_SOURCE.get());
        com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(STEEL_POWER_UNIT.get(), POWER_UNIT_SOURCE.get());
        for (DeferredBlock<PowerUnitBlock> unit : List.of(POWER_UNIT, STEEL_POWER_UNIT)) {
            double impact = unit.get().tier().unitImpact;
            BlockStressValues.IMPACTS.register(unit.get(), () -> impact);
        }
        for (DeferredBlock<MotorBlock> motor : List.of(MOTOR, STEEL_MOTOR)) {
            HydraulicTier tier = motor.get().tier();
            double capacity = tier.unitImpact * tier.baseEfficiency / 100.0;
            BlockStressValues.CAPACITIES.register(motor.get(), () -> capacity);
            BlockStressValues.RPM.register(motor.get(), new BlockStressValues.GeneratedRpm(tier.maxMotorRpm, true));
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POWER_UNIT_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ACCUMULATOR_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(LINE_ITEM.toStack(), STEEL_LINE_ITEM.toStack(), POWER_UNIT_ITEM.toStack(), STEEL_POWER_UNIT_ITEM.toStack(),
            MOTOR_ITEM.toStack(), STEEL_MOTOR_ITEM.toStack(), ACCUMULATOR_ITEM.toStack(), PRESS_ITEM.toStack(),
            COMPRESSED_PRESS_ITEM.toStack());
    }
}
