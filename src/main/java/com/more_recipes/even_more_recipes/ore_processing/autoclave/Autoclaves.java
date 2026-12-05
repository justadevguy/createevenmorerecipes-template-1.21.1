package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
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
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the Autoclave and the Compressed Autoclave (see {@link AutoclaveBlockEntity}). */
public final class Autoclaves {

    public static final DeferredBlock<AutoclaveBlock> AUTOCLAVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "autoclave", props -> new AutoclaveBlock(props, false), properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> AUTOCLAVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(AUTOCLAVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoclaveBlockEntity>> AUTOCLAVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("autoclave", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AutoclaveBlockEntity(Autoclaves.AUTOCLAVE_BE.get(), pos, state, false),
            AUTOCLAVE.get()).build(null));

    public static final DeferredBlock<AutoclaveBlock> COMPRESSED_AUTOCLAVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_autoclave", props -> new AutoclaveBlock(props, true), properties(MapColor.COLOR_BLACK));
    public static final DeferredItem<BlockItem> COMPRESSED_AUTOCLAVE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_AUTOCLAVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoclaveBlockEntity>> COMPRESSED_AUTOCLAVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_autoclave", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AutoclaveBlockEntity(Autoclaves.COMPRESSED_AUTOCLAVE_BE.get(), pos, state, true),
            COMPRESSED_AUTOCLAVE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both autoclaves: a Display Link on either shows its status, heat and tanks. */
    public static final DeferredHolder<DisplaySource, AutoclaveDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("autoclave", AutoclaveDisplaySource::new);

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);
    /** The Tenfold advancement's trigger: an Ultra-heat run finished with a result matching the predicate. */
    public static final DeferredHolder<CriterionTrigger<?>, AutoclaveUltraTrigger> ULTRA_GROWTH_TRIGGER =
        TRIGGERS.register("autoclave_ultra_growth", AutoclaveUltraTrigger::new);

    private Autoclaves() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        // noOcclusion: the vessel is an octagon, so neighbours must still draw their faces against it.
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    /** Called from {@code Refinery.init()}: loading the class adds the blocks, items and block entities. */
    public static void init() {}

    /** Called from the mod constructor: registers the Display Source. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        TRIGGERS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress impact per RPM (8, and 8x that for the Compressed one), Display Link source. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(AUTOCLAVE.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_AUTOCLAVE.get(), DISPLAY_SOURCE.get());
        BlockStressValues.IMPACTS.register(AUTOCLAVE.get(), () -> AutoclaveBlockEntity.STRESS_IMPACT);
        BlockStressValues.IMPACTS.register(COMPRESSED_AUTOCLAVE.get(),
            () -> AutoclaveBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<AutoclaveBlockEntity> type : List.of(AUTOCLAVE_BE.get(), COMPRESSED_AUTOCLAVE_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(AUTOCLAVE_ITEM.toStack(), COMPRESSED_AUTOCLAVE_ITEM.toStack());
    }
}
