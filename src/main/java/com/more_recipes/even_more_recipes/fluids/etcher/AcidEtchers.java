package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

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

/** Holder of the Acid Etching Bath, Compressed Acid Etching Bath, and the {@code acid_etching} recipe type. */
public final class AcidEtchers {

    public static final WorkshopRecipeType ACID_ETCHING =
        WorkshopRecipeType.create("acid_etching", AcidEtchingRecipe::new);

    public static final DeferredBlock<AcidEtcherBlock> ACID_ETCHER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("acid_etcher",
            props -> new AcidEtcherBlock(props, false, () -> AcidEtchers.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ACID_ETCHER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("acid_etcher", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AcidEtcherBlockEntity(AcidEtchers.BE.get(), pos, state, false), ACID_ETCHER.get()).build(null));

    public static final DeferredBlock<AcidEtcherBlock> COMPRESSED_ACID_ETCHER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_acid_etcher",
            props -> new AcidEtcherBlock(props, true, () -> AcidEtchers.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_ACID_ETCHER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcidEtcherBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_acid_etcher", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AcidEtcherBlockEntity(AcidEtchers.COMPRESSED_BE.get(), pos, state, true),
            COMPRESSED_ACID_ETCHER.get()).build(null));

    static {
        WorkshopMachines.armPoint("acid_etcher", ACID_ETCHER);
        WorkshopMachines.armPoint("compressed_acid_etcher", COMPRESSED_ACID_ETCHER);
    }

    private AcidEtchers() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack());
    }
}
