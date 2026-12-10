package com.more_recipes.even_more_recipes.fluids.reformer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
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

/** Holder of the Catalytic Reformer and Compressed Catalytic Reformer. */
public final class Reformers {

    public static final DeferredBlock<ChemKineticBlock<ReformerBlockEntity>> REFORMER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("catalytic_reformer",
            props -> new ChemKineticBlock<>(props, ReformerBlockEntity.class, () -> Reformers.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REFORMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReformerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("catalytic_reformer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ReformerBlockEntity(Reformers.BE.get(), pos, state, false), REFORMER.get()).build(null));

    public static final DeferredBlock<ChemKineticBlock<ReformerBlockEntity>> COMPRESSED_REFORMER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_catalytic_reformer",
            props -> new ChemKineticBlock<>(props, ReformerBlockEntity.class, () -> Reformers.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_REFORMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReformerBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_catalytic_reformer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ReformerBlockEntity(Reformers.COMPRESSED_BE.get(), pos, state, true),
            COMPRESSED_REFORMER.get()).build(null));

    private Reformers() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(REFORMER.get(), () -> ReformerBlockEntity.STRESS);
        double compressedImpact = ReformerBlockEntity.STRESS * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_REFORMER.get(), () -> compressedImpact);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.core().itemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.core().itemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack());
    }
}
