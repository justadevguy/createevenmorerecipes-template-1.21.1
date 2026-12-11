package com.more_recipes.even_more_recipes.homestead.lighting;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H10 Lighting & Signal Flares: Oil Lantern, Tallow Candle, Stone Brazier, Signal Flares, Copper Flare Tube.
 */
public final class HomesteadLighting {

    private HomesteadLighting() {}

    public static final DeferredBlock<LanternBlock> OIL_LANTERN =
        CreateEvenMoreRecipes.BLOCKS.register("oil_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(2.0f).sound(SoundType.LANTERN).lightLevel(s -> 15).noOcclusion()));
    public static final DeferredItem<BlockItem> OIL_LANTERN_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("oil_lantern",
            () -> new BlockItem(OIL_LANTERN.get(), new Item.Properties()));

    public static final DeferredBlock<CandleBlock> TALLOW_CANDLE =
        CreateEvenMoreRecipes.BLOCKS.register("tallow_candle",
            () -> new CandleBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND).strength(0.1f).sound(SoundType.CANDLE)
                .lightLevel(CandleBlock.LIGHT_EMISSION).noOcclusion()));
    public static final DeferredItem<BlockItem> TALLOW_CANDLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("tallow_candle",
            () -> new BlockItem(TALLOW_CANDLE.get(), new Item.Properties()));

    public static final DeferredBlock<StoneBrazierBlock> STONE_BRAZIER =
        CreateEvenMoreRecipes.BLOCKS.register("stone_brazier",
            () -> new StoneBrazierBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE).strength(2.5f).sound(SoundType.STONE)
                .lightLevel(s -> s.getValue(StoneBrazierBlock.LIT) ? 15 : 0).noOcclusion()));
    public static final DeferredItem<BlockItem> STONE_BRAZIER_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("stone_brazier",
            () -> new BlockItem(STONE_BRAZIER.get(), new Item.Properties()));

    public static final DeferredItem<Item> SIGNAL_FLARE_RED =
        CreateEvenMoreRecipes.ITEMS.register("signal_flare_red", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SIGNAL_FLARE_AMBER =
        CreateEvenMoreRecipes.ITEMS.register("signal_flare_amber", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SIGNAL_FLARE_GREEN =
        CreateEvenMoreRecipes.ITEMS.register("signal_flare_green", () -> new Item(new Item.Properties()));

    public static final DeferredItem<FlareTubeItem> FLARE_TUBE =
        CreateEvenMoreRecipes.ITEMS.register("flare_tube",
            () -> new FlareTubeItem(new Item.Properties().durability(128)));

    public static void init() {}

    public static void tabItems(List<ItemStack> items) {
        items.add(OIL_LANTERN_ITEM.toStack());
        items.add(TALLOW_CANDLE_ITEM.toStack());
        items.add(STONE_BRAZIER_ITEM.toStack());
        items.add(SIGNAL_FLARE_RED.toStack());
        items.add(SIGNAL_FLARE_AMBER.toStack());
        items.add(SIGNAL_FLARE_GREEN.toStack());
        items.add(FLARE_TUBE.toStack());
    }
}
