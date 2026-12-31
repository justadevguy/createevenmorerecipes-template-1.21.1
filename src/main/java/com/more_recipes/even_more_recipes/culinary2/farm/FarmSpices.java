package com.more_recipes.even_more_recipes.culinary2.farm;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

/**
 * Culinary II chat 1: four more spices (items of the tag {@code culinary_spices}, like the first six) and the Large Spice Rack
 * (18 slots). Mirrored by {@code culinary2_table.SPICES2}. Ginger Powder and Paprika are milled, Turmeric Powder is mixed and Toasted
 * Sesame is toasted from Sesame Seeds; nothing turns a spice back into a plant. The herbs (bush produce) are in the same tag.
 */
public final class FarmSpices {

    private static final List<DeferredItem<Item>> ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> GINGER_POWDER = spice("ginger_powder");
    public static final DeferredItem<Item> PAPRIKA = spice("paprika");
    public static final DeferredItem<Item> TURMERIC_POWDER = spice("turmeric_powder");
    public static final DeferredItem<Item> TOASTED_SESAME = spice("toasted_sesame");

    public static final DeferredBlock<LargeSpiceRackBlock> LARGE_SPICE_RACK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "large_spice_rack", LargeSpiceRackBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f)
            .sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> LARGE_SPICE_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LARGE_SPICE_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeSpiceRackBlockEntity>> LARGE_SPICE_RACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("large_spice_rack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LargeSpiceRackBlockEntity(FarmSpices.LARGE_SPICE_RACK_BE.get(), pos, state),
            LARGE_SPICE_RACK.get()).build(null));

    private FarmSpices() {}

    private static DeferredItem<Item> spice(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        ITEMS.add(item);
        return item;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LARGE_SPICE_RACK_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(LARGE_SPICE_RACK_ITEM.toStack());
        for (DeferredItem<Item> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
