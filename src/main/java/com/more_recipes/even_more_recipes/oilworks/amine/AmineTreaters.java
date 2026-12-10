package com.more_recipes.even_more_recipes.oilworks.amine;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;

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

/** Holder of the Amine Treater and its Compressed tier (Oil Works S1). */
public final class AmineTreaters {

    public static final DeferredBlock<ChemBlock<AmineTreaterBlockEntity>> BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("amine_treater",
            props -> new ChemBlock<>(props, AmineTreaterBlockEntity.class, () -> AmineTreaters.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmineTreaterBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("amine_treater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AmineTreaterBlockEntity(AmineTreaters.BE.get(), pos, state, false), BLOCK.get()).build(null));

    public static final DeferredBlock<ChemBlock<AmineTreaterBlockEntity>> COMPRESSED_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_amine_treater",
            props -> new ChemBlock<>(props, AmineTreaterBlockEntity.class, () -> AmineTreaters.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmineTreaterBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_amine_treater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AmineTreaterBlockEntity(AmineTreaters.COMPRESSED_BE.get(), pos, state, true), COMPRESSED_BLOCK.get()).build(null));

    private AmineTreaters() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<AmineTreaterBlockEntity> type : List.of(BE.get(), COMPRESSED_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.core().itemHandler);
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack());
    }
}
