package com.more_recipes.even_more_recipes.fluids.hydrotreater;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.simibubi.create.api.stress.BlockStressValues;

import com.more_recipes.even_more_recipes.util.BlockKit;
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

/** Holder of the Hydrotreater (S3): block, item, block entity type. Recipe type: {@code ChemRecipe.Kind.HYDROTREATING}. */
public final class Hydrotreaters {

    public static final DeferredBlock<ChemKineticBlock<HydrotreaterBlockEntity>> HYDROTREATER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("hydrotreater",
            props -> new ChemKineticBlock<>(props, HydrotreaterBlockEntity.class, () -> Hydrotreaters.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HYDROTREATER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydrotreaterBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("hydrotreater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HydrotreaterBlockEntity(Hydrotreaters.BE.get(), pos, state, false), HYDROTREATER.get()).build(null));

    public static final BlockKit<ChemKineticBlock<HydrotreaterBlockEntity>, HydrotreaterBlockEntity> COMPRESSED =
        BlockKit.block("compressed_hydrotreater",
                props -> new ChemKineticBlock<>(props, HydrotreaterBlockEntity.class, () -> Hydrotreaters.COMPRESSED.type()),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion())
            .<HydrotreaterBlockEntity>entity((type, pos, state) -> new HydrotreaterBlockEntity(type, pos, state, true))
            .stress(HydrotreaterBlockEntity.STRESS * CompressedMachine.STRESS_MULTIPLIER)
            .items(be -> be.core().itemHandler).fluids(be -> be.core().fluidHandler);

    private Hydrotreaters() {}

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(HYDROTREATER.get(), () -> HydrotreaterBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.core().itemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED.stack());
    }
}
