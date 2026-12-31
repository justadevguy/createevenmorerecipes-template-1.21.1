package com.more_recipes.even_more_recipes.fluids3.chem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.reactor.Reactors;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
 * Fluid Expansion III chat 2, Exotic Chemistry: the PTFE and Compressed PTFE fluid tiers (the only fluid blocks that hold
 * superacids, corrosion level C3), the fluorine / PTFE items, the (Compressed) Titanium Chemical Reactor (runs the
 * {@code "titanium": true} reacting recipes), the Ozone Generator and the syngas fuels ({@link ChemFuels}). The Gasifier and the
 * Fischer-Tropsch Reactor are Industry III framework machines (FrameMachine.ALL). See {@code guide/systems/fluid-expansion-3.md}.
 */
public final class Chem {

    public static final FluidSet PTFE = new FluidSet(FluidTier.PTFE, CreateEvenMoreRecipes.BLOCKS,
        CreateEvenMoreRecipes.ITEMS, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES);
    public static final FluidSet COMPRESSED_PTFE = new FluidSet(FluidTier.COMPRESSED_PTFE, CreateEvenMoreRecipes.BLOCKS,
        CreateEvenMoreRecipes.ITEMS, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES);

    public static final DeferredItem<Item> FLUORITE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fluorite");
    public static final DeferredItem<Item> PTFE_RESIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("ptfe_resin");
    public static final DeferredItem<Item> PTFE_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("ptfe_sheet");
    /** Works as a Pipe Patch (item tag {@code pipe_patches}, see FluidMechanics). */
    public static final DeferredItem<Item> PTFE_TAPE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("ptfe_tape");

    private static BlockBehaviour.Properties reactorProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(5f, 10f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<TitaniumReactorBlock> TITANIUM_REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "titanium_chemical_reactor", props -> new TitaniumReactorBlock(props, false), reactorProperties());
    public static final DeferredItem<BlockItem> TITANIUM_REACTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TITANIUM_REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumReactorBlockEntity>> TITANIUM_REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("titanium_chemical_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumReactorBlockEntity(Chem.TITANIUM_REACTOR_BE.get(), pos, state, false),
            TITANIUM_REACTOR.get()).build(null));

    public static final DeferredBlock<TitaniumReactorBlock> COMPRESSED_TITANIUM_REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_titanium_chemical_reactor", props -> new TitaniumReactorBlock(props, true), reactorProperties());
    public static final DeferredItem<BlockItem> COMPRESSED_TITANIUM_REACTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_TITANIUM_REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumReactorBlockEntity>> COMPRESSED_TITANIUM_REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_titanium_chemical_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumReactorBlockEntity(Chem.COMPRESSED_TITANIUM_REACTOR_BE.get(), pos, state, true),
            COMPRESSED_TITANIUM_REACTOR.get()).build(null));

    public static final Machine<OzoneGeneratorBlock, OzoneGeneratorBlockEntity> OZONE_GENERATOR = WorkshopMachines.register(
        "ozone_generator", p -> new OzoneGeneratorBlock(p, false), OzoneGeneratorBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops());
    public static final Machine<OzoneGeneratorBlock, OzoneGeneratorBlockEntity> COMPRESSED_OZONE_GENERATOR = WorkshopMachines.register(
        "compressed_ozone_generator", p -> new OzoneGeneratorBlock(p, true), OzoneGeneratorBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE).strength(4.5f, 9.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops());

    private Chem() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(TITANIUM_REACTOR.get(), () -> ReactorBlockEntity.STRESS_IMPACT);
        double compressedImpact = ReactorBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_TITANIUM_REACTOR.get(), () -> compressedImpact);
        DisplaySource.BY_BLOCK.add(TITANIUM_REACTOR.get(), Reactors.DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_TITANIUM_REACTOR.get(), Reactors.DISPLAY_SOURCE.get());
        WorkshopMachines.stress(OZONE_GENERATOR.block(), OzoneGeneratorBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_OZONE_GENERATOR.block(), OzoneGeneratorBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(OZONE_GENERATOR.block().get(), com.more_recipes.even_more_recipes.fluids3.earth.Earth.MACHINE_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_OZONE_GENERATOR.block().get(), com.more_recipes.even_more_recipes.fluids3.earth.Earth.MACHINE_DISPLAY.get());
        ChemFuels.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<TitaniumReactorBlockEntity> type : List.of(TITANIUM_REACTOR_BE.get(), COMPRESSED_TITANIUM_REACTOR_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, OZONE_GENERATOR.type().get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_OZONE_GENERATOR.type().get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(FLUORITE.toStack(), PTFE_RESIN.toStack(), PTFE_SHEET.toStack(),
            PTFE_TAPE.toStack(), TITANIUM_REACTOR_ITEM.toStack(), COMPRESSED_TITANIUM_REACTOR_ITEM.toStack(), OZONE_GENERATOR.stack(),
            COMPRESSED_OZONE_GENERATOR.stack()));
        for (FluidSet set : List.of(PTFE, COMPRESSED_PTFE))
            for (DeferredItem<?> item : set.items())
                items.add(new ItemStack(item.get()));
        return items;
    }

    /** JEI info pages: one per item, text key {@code createevenmorerecipes.info.fluids3.<id>}. */
    public static void registerInfo(BiConsumer<ItemStack, String> info) {
        info.accept(FLUORITE.toStack(), "fluorite");
        info.accept(PTFE_SHEET.toStack(), "ptfe_sheet");
        info.accept(PTFE_TAPE.toStack(), "ptfe_tape");
        info.accept(TITANIUM_REACTOR_ITEM.toStack(), "titanium_chemical_reactor");
        info.accept(COMPRESSED_TITANIUM_REACTOR_ITEM.toStack(), "titanium_chemical_reactor");
        info.accept(OZONE_GENERATOR.stack(), "ozone_generator");
        info.accept(COMPRESSED_OZONE_GENERATOR.stack(), "compressed_power");
        info.accept(new ItemStack(PTFE.tank.get()), "ptfe_tier");
        info.accept(new ItemStack(COMPRESSED_PTFE.tank.get()), "ptfe_tier");
    }
}
