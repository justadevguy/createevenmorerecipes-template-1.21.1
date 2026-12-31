package com.more_recipes.even_more_recipes.gemworks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The lab-only gems of Gemworks chat 2 (ruby, sapphire, topaz, peridot, opal): per gem a rough and a flawless rough
 * ({@code lab_rough_<id>}, {@code flawless_lab_rough_<id>}), the polished gem ({@code <id>}), a storage block
 * ({@code <id>_block}) and, except for the opal, a dopant ({@code <id>_dopant}) that colours the growth. They have no
 * ore and no worldgen: the Verneuil Furnace (ruby, sapphire) and the Autoclave (topaz, peridot, opal) grow them, and only
 * polishing (later faceting) consumes the roughs. Plain items, so one loop registers all of them.
 */
public final class LabGems {

    public static final List<String> IDS = List.of("ruby", "sapphire", "topaz", "peridot", "opal");
    private static final Map<String, MapColor> COLOURS = Map.of("ruby", MapColor.CRIMSON_NYLIUM, "sapphire", MapColor.LAPIS,
        "topaz", MapColor.GOLD, "peridot", MapColor.EMERALD, "opal", MapColor.QUARTZ);

    public static final Map<String, DeferredItem<Item>> ROUGH = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> FLAWLESS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> CUT = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> DOPANT = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<Block>> BLOCK = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> BLOCK_ITEM = new LinkedHashMap<>();

    static {
        for (String id : IDS) {
            ROUGH.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("lab_rough_" + id));
            FLAWLESS.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("flawless_lab_rough_" + id));
            CUT.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id));
            if (!id.equals("opal"))
                DOPANT.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id + "_dopant"));
            DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(id + "_block",
                BlockBehaviour.Properties.of().mapColor(COLOURS.get(id)).strength(3f, 6f).sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops());
            BLOCK.put(id, block);
            BLOCK_ITEM.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private LabGems() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** Creative tab rows: per gem its dopant, both roughs, the cut gem and the block. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> out = new ArrayList<>();
        for (String id : IDS) {
            if (DOPANT.containsKey(id))
                out.add(DOPANT.get(id).toStack());
            out.add(ROUGH.get(id).toStack());
            out.add(FLAWLESS.get(id).toStack());
            out.add(CUT.get(id).toStack());
            out.add(BLOCK_ITEM.get(id).toStack());
        }
        return out;
    }
}
