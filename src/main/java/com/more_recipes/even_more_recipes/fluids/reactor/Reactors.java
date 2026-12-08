package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Holder of the Chemical Reactor (Fluid Expansion F5a): the {@code reacting} recipe type, the block, item and block
 * entity type, the Display Source. See {@code guide/systems/fluid-expansion.md}.
 */
public final class Reactors {

    public static final WorkshopRecipeType REACTING = WorkshopRecipeType.create("reacting", ReactingRecipe.Serializer::new);

    public static final DeferredBlock<ReactorBlock> REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "chemical_reactor", props -> new ReactorBlock(props, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion());
    public static final DeferredItem<BlockItem> REACTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBlockEntity>> REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("chemical_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ReactorBlockEntity(Reactors.REACTOR_BE.get(), pos, state, false), REACTOR.get()).build(null));

    public static final DeferredBlock<ReactorBlock> COMPRESSED_REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_chemical_reactor", props -> new ReactorBlock(props, true),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_REACTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBlockEntity>> COMPRESSED_REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_chemical_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ReactorBlockEntity(Reactors.COMPRESSED_REACTOR_BE.get(), pos, state, true),
            COMPRESSED_REACTOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ReactorDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("chemical_reactor", ReactorDisplaySource::new);

    private Reactors() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 16 SU per RPM and the Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(REACTOR.get(), () -> ReactorBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(REACTOR.get(), DISPLAY_SOURCE.get());
        double compressedImpact = ReactorBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_REACTOR.get(), () -> compressedImpact);
        DisplaySource.BY_BLOCK.add(COMPRESSED_REACTOR.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<ReactorBlockEntity> type : List.of(REACTOR_BE.get(), COMPRESSED_REACTOR_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(REACTOR_ITEM.toStack(), COMPRESSED_REACTOR_ITEM.toStack());
    }
}
