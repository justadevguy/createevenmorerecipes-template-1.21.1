package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks stage M7a: Pneumatic Tubes (tube, junction, endpoint, Air Compressor); see {@code guide/systems/millworks.md}.
 * Everything else of the network is in this package: {@link PneumaticNetwork} (graph, power, routing),
 * {@link PneumaticNodeBlockEntity} (the stacks in flight), {@link ClientFlights} and {@code client/} (drawing them).
 */
public final class Pneumatics {

    private static final BlockBehaviour.Properties BRONZE = BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER).strength(2.0f, 6.0f).noOcclusion().requiresCorrectToolForDrops();

    public static final DeferredBlock<PneumaticTubeBlock> TUBE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("pneumatic_tube", PneumaticTubeBlock::new, BRONZE);
    public static final DeferredBlock<PneumaticJunctionBlock> JUNCTION =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("pneumatic_tube_junction", PneumaticJunctionBlock::new, BRONZE);
    public static final DeferredBlock<PneumaticEndpointBlock> ENDPOINT =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("pneumatic_tube_endpoint", PneumaticEndpointBlock::new, BRONZE);
    public static final DeferredBlock<AirCompressorBlock> COMPRESSOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "air_compressor", AirCompressorBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(3.5f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> TUBE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TUBE);
    public static final DeferredItem<BlockItem> JUNCTION_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(JUNCTION);
    public static final DeferredItem<BlockItem> ENDPOINT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ENDPOINT);
    public static final DeferredItem<BlockItem> COMPRESSOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PneumaticTubeBlockEntity>> TUBE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pneumatic_tube", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PneumaticTubeBlockEntity(Pneumatics.TUBE_BE.get(), pos, state), TUBE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PneumaticJunctionBlockEntity>> JUNCTION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pneumatic_tube_junction", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PneumaticJunctionBlockEntity(Pneumatics.JUNCTION_BE.get(), pos, state), JUNCTION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PneumaticEndpointBlockEntity>> ENDPOINT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pneumatic_tube_endpoint", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PneumaticEndpointBlockEntity(Pneumatics.ENDPOINT_BE.get(), pos, state), ENDPOINT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AirCompressorBlockEntity>> COMPRESSOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("air_compressor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AirCompressorBlockEntity(Pneumatics.COMPRESSOR_BE.get(), pos, state), COMPRESSOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, EndpointDisplaySource> ENDPOINT_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("pneumatic_tube_endpoint", EndpointDisplaySource::new);

    /** Stress of the Air Compressor in SU per RPM. */
    public static final double COMPRESSOR_STRESS = 8.0;

    private Pneumatics() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(PneumaticPackets::register);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(COMPRESSOR.get(), () -> COMPRESSOR_STRESS);
        DisplaySource.BY_BLOCK.add(ENDPOINT.get(), ENDPOINT_DISPLAY_SOURCE.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(TUBE_ITEM.get()));
        items.add(new ItemStack(JUNCTION_ITEM.get()));
        items.add(new ItemStack(ENDPOINT_ITEM.get()));
        items.add(new ItemStack(COMPRESSOR_ITEM.get()));
    }
}
