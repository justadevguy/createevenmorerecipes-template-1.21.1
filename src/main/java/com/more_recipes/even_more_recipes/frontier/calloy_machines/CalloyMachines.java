package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;

import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
 * FR25: Seven new Calloy machines (Torque Converter, Hopper-Sorter, Rolling Mill, Ore Washer, Auto-Planter,
 * Tool Forge, Pressure Valve).
 */
public final class CalloyMachines {

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<CalloyTorqueConverterBlock> TORQUE_CONVERTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_torque_converter", CalloyTorqueConverterBlock::new, metal());
    public static final DeferredItem<BlockItem> TORQUE_CONVERTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TORQUE_CONVERTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CalloyTorqueConverterBlockEntity>> TORQUE_CONVERTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_torque_converter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CalloyTorqueConverterBlockEntity(CalloyMachines.TORQUE_CONVERTER_BE.get(), pos, state),
            TORQUE_CONVERTER.get()).build(null));

    public static final DeferredBlock<CalloyHopperSorterBlock> HOPPER_SORTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_hopper_sorter", CalloyHopperSorterBlock::new, metal());
    public static final DeferredItem<BlockItem> HOPPER_SORTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HOPPER_SORTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CalloyHopperSorterBlockEntity>> HOPPER_SORTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_hopper_sorter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CalloyHopperSorterBlockEntity(CalloyMachines.HOPPER_SORTER_BE.get(), pos, state),
            HOPPER_SORTER.get()).build(null));

    public static final Machine<CalloyRollingMillBlock, CalloyRollingMillBlockEntity> ROLLING_MILL =
        WorkshopMachines.register("calloy_rolling_mill",
            CalloyRollingMillBlock::new, CalloyRollingMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    public static final DeferredBlock<CalloyOreWasherBlock> ORE_WASHER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_ore_washer", CalloyOreWasherBlock::new, metal());
    public static final DeferredItem<BlockItem> ORE_WASHER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ORE_WASHER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CalloyOreWasherBlockEntity>> ORE_WASHER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_ore_washer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CalloyOreWasherBlockEntity(CalloyMachines.ORE_WASHER_BE.get(), pos, state),
            ORE_WASHER.get()).build(null));

    public static final DeferredBlock<CalloyAutoPlanterBlock> AUTO_PLANTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_auto_planter", CalloyAutoPlanterBlock::new, metal());
    public static final DeferredItem<BlockItem> AUTO_PLANTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(AUTO_PLANTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CalloyAutoPlanterBlockEntity>> AUTO_PLANTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_auto_planter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CalloyAutoPlanterBlockEntity(CalloyMachines.AUTO_PLANTER_BE.get(), pos, state),
            AUTO_PLANTER.get()).build(null));

    public static final DeferredBlock<CalloyToolForgeBlock> TOOL_FORGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_tool_forge", CalloyToolForgeBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL).noOcclusion());
    public static final DeferredItem<BlockItem> TOOL_FORGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TOOL_FORGE);

    public static final DeferredBlock<CalloyPressureValveBlock> PRESSURE_VALVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_pressure_valve", CalloyPressureValveBlock::new, metal());
    public static final DeferredItem<BlockItem> PRESSURE_VALVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PRESSURE_VALVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidValveBlockEntity>> PRESSURE_VALVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_pressure_valve", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FluidValveBlockEntity(CalloyMachines.PRESSURE_VALVE_BE.get(), pos, state),
            PRESSURE_VALVE.get()).build(null));

    static {
        WorkshopMachines.armPoint("calloy_rolling_mill", ROLLING_MILL.block());
    }

    private CalloyMachines() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(TORQUE_CONVERTER.get(), () -> 0.0);
        BlockStressValues.IMPACTS.register(PRESSURE_VALVE.get(), () -> 0.0);
        WorkshopMachines.stress(ROLLING_MILL.block(), CalloyRollingMillBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(ROLLING_MILL.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        BlockStressValues.IMPACTS.register(ORE_WASHER.get(), () -> CalloyOreWasherBlockEntity.STRESS_IMPACT);
        BlockStressValues.IMPACTS.register(AUTO_PLANTER.get(), () -> CalloyAutoPlanterBlockEntity.STRESS_IMPACT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HOPPER_SORTER_BE.get(), (be, side) -> be.itemHandler());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROLLING_MILL.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ORE_WASHER_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ORE_WASHER_BE.get(),
            (be, side) -> side == Direction.DOWN ? null : be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AUTO_PLANTER_BE.get(),
            (be, side) -> side == Direction.DOWN ? null : be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            TORQUE_CONVERTER_ITEM.toStack(),
            HOPPER_SORTER_ITEM.toStack(),
            ROLLING_MILL.stack(),
            ORE_WASHER_ITEM.toStack(),
            AUTO_PLANTER_ITEM.toStack(),
            TOOL_FORGE_ITEM.toStack(),
            PRESSURE_VALVE_ITEM.toStack()
        );
    }
}
