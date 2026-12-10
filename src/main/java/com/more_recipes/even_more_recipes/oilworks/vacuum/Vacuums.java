package com.more_recipes.even_more_recipes.oilworks.vacuum;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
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
 * Oil Works S3: the Vacuum Segment ({@code vacuum_segment}, a Distillation Column level) and the Vacuum Pump
 * ({@code vacuum_pump}, kinetic) that holds it under vacuum. Hooked into {@code OilWorks} with one line per method.
 */
public final class Vacuums {

    /** Stress impact of the pump per RPM (16 SU/RPM). */
    public static final double PUMP_STRESS = 16;

    public static final DeferredBlock<VacuumSegmentBlock> SEGMENT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "vacuum_segment", VacuumSegmentBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> SEGMENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEGMENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumSegmentBlockEntity>> SEGMENT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("vacuum_segment", () -> BlockEntityType.Builder.of(
            (pos, state) -> new VacuumSegmentBlockEntity(Vacuums.SEGMENT_BE.get(), pos, state), SEGMENT.get()).build(null));

    public static final DeferredBlock<VacuumPumpBlock> PUMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "vacuum_pump", VacuumPumpBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> PUMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PUMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumPumpBlockEntity>> PUMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("vacuum_pump", () -> BlockEntityType.Builder.of(
            (pos, state) -> new VacuumPumpBlockEntity(Vacuums.PUMP_BE.get(), pos, state), PUMP.get()).build(null));

    private Vacuums() {}

    /** Loading the class registers the blocks, items and block entity types. */
    public static void init() {}

    /** In {@code enqueueWork}: the pump's stress impact. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(PUMP.get(), () -> PUMP_STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SEGMENT_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SEGMENT_ITEM.toStack(), PUMP_ITEM.toStack());
    }
}
