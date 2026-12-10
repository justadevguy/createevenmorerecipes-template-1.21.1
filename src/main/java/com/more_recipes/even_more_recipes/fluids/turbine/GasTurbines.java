package com.more_recipes.even_more_recipes.fluids.turbine;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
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

/** Holder of the Steel Gas Turbine and Compressed Gas Turbine. */
public final class GasTurbines {

    public static final DeferredBlock<GasTurbineBlock> GAS_TURBINE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("gas_turbine",
            props -> new GasTurbineBlock(props, false),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAS_TURBINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasTurbineBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gas_turbine", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasTurbineBlockEntity(GasTurbines.BE.get(), pos, state, false), GAS_TURBINE.get()).build(null));

    public static final DeferredBlock<GasTurbineBlock> COMPRESSED_GAS_TURBINE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_gas_turbine",
            props -> new GasTurbineBlock(props, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_GAS_TURBINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasTurbineBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_gas_turbine", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GasTurbineBlockEntity(GasTurbines.COMPRESSED_BE.get(), pos, state, true),
            COMPRESSED_GAS_TURBINE.get()).build(null));

    private GasTurbines() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(GAS_TURBINE.get(), () -> GasTurbineBlockEntity.CAPACITY);
        double compressedCap = GasTurbineBlockEntity.CAPACITY * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.CAPACITIES.register(COMPRESSED_GAS_TURBINE.get(), () -> compressedCap);
        BlockStressValues.RPM.register(GAS_TURBINE.get(), new BlockStressValues.GeneratedRpm(GasTurbineBlockEntity.RPM, true));
        BlockStressValues.RPM.register(COMPRESSED_GAS_TURBINE.get(), new BlockStressValues.GeneratedRpm(GasTurbineBlockEntity.RPM, true));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack());
    }
}
