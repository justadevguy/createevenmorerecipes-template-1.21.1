package com.more_recipes.even_more_recipes.culinary.spices;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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
 * The spices of the Culinary update (chat 1) and the Spice Rack that stores them. Spices are plain items in the item tag
 * {@code createevenmorerecipes:culinary_spices}; later chats' recipes consume them. Nothing turns a spice back into a plant.
 * Sources: Black Pepper, Chili Powder and Garlic Powder are milled (Create Millstone), Cinnamon comes off jungle logs in the
 * Debarker, Vanilla Extract and Curry Powder are mixed.
 */
public final class Spices {

    public static final TagKey<Item> SPICES = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "culinary_spices"));

    private static final List<DeferredItem<Item>> ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> BLACK_PEPPER = spice("black_pepper");
    public static final DeferredItem<Item> CHILI_POWDER = spice("chili_powder");
    public static final DeferredItem<Item> GARLIC_POWDER = spice("garlic_powder");
    public static final DeferredItem<Item> CINNAMON_STICK = spice("cinnamon_stick");
    public static final DeferredItem<Item> VANILLA_EXTRACT = spice("vanilla_extract");
    public static final DeferredItem<Item> CURRY_POWDER = spice("curry_powder");

    public static final DeferredBlock<SpiceRackBlock> SPICE_RACK = CreateEvenMoreRecipes.BLOCKS.registerBlock("spice_rack",
        SpiceRackBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD)
            .noOcclusion());
    public static final DeferredItem<BlockItem> SPICE_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SPICE_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiceRackBlockEntity>> SPICE_RACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("spice_rack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SpiceRackBlockEntity(Spices.SPICE_RACK_BE.get(), pos, state), SPICE_RACK.get()).build(null));

    private Spices() {}

    private static DeferredItem<Item> spice(String id) {
        DeferredItem<Item> item = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
        ITEMS.add(item);
        return item;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SPICE_RACK_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(SPICE_RACK_ITEM.toStack());
        for (DeferredItem<Item> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}
