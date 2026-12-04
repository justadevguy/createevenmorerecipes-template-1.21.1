package com.more_recipes.even_more_recipes.ore_processing.centrifuge;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the Centrifuge and the Compressed Centrifuge (see {@link CentrifugeBlockEntity}). */
public final class Centrifuges {

    public static final DeferredBlock<CentrifugeBlock> CENTRIFUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "centrifuge", props -> new CentrifugeBlock(props, false), properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> CENTRIFUGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CENTRIFUGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("centrifuge", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CentrifugeBlockEntity(Centrifuges.CENTRIFUGE_BE.get(), pos, state, false),
            CENTRIFUGE.get()).build(null));

    public static final DeferredBlock<CentrifugeBlock> COMPRESSED_CENTRIFUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_centrifuge", props -> new CentrifugeBlock(props, true), properties(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> COMPRESSED_CENTRIFUGE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_CENTRIFUGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> COMPRESSED_CENTRIFUGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_centrifuge", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CentrifugeBlockEntity(Centrifuges.COMPRESSED_CENTRIFUGE_BE.get(), pos, state, true),
            COMPRESSED_CENTRIFUGE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both centrifuges: a Display Link on either shows its status and tanks. */
    public static final DeferredHolder<DisplaySource, CentrifugeDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("centrifuge", CentrifugeDisplaySource::new);

    private Centrifuges() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        // noOcclusion: the side panels are glass, so neighbours must still draw their faces against it.
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /** Called from the mod constructor: loading the class adds the blocks, items and block entities. */
    public static void init() {}

    /** Called from the mod constructor: registers the Display Source. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress impact per RPM (8, and 8x that for the Compressed one), Display Link source. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(CENTRIFUGE.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_CENTRIFUGE.get(), DISPLAY_SOURCE.get());
        BlockStressValues.IMPACTS.register(CENTRIFUGE.get(), () -> CentrifugeBlockEntity.STRESS_IMPACT);
        BlockStressValues.IMPACTS.register(COMPRESSED_CENTRIFUGE.get(),
            () -> CentrifugeBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<CentrifugeBlockEntity> type : List.of(CENTRIFUGE_BE.get(), COMPRESSED_CENTRIFUGE_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(CENTRIFUGE_ITEM.toStack(), COMPRESSED_CENTRIFUGE_ITEM.toStack());
    }
}
