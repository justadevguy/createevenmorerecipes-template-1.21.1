package com.more_recipes.even_more_recipes.fluids2.neon;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Line 9 Noble Gases, lighting and glass (Fluid Expansion II X3): the Glass Tube, the 18 Neon Tubes (16 dye colours plus
 * Krypton and Xenon, light 12) and Krypton Glass with its pane. Their assets come from {@code tools/fluids2/gen_x3_gases.py};
 * the Spout / Glassblowing recipes that make them are stage X7's.
 */
public final class NeonTubes {

    /** Neon Tube colour names in registration order: the 16 dye colours, then the gas-lit ones. */
    public static final List<String> COLOURS = colours();
    public static final Map<String, DeferredBlock<NeonTubeBlock>> TUBES = new LinkedHashMap<>();
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    public static final DeferredItem<Item> GLASS_TUBE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("glass_tube");
    public static final DeferredBlock<TransparentBlock> KRYPTON_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "krypton_glass", TransparentBlock::new, glass());
    public static final DeferredItem<BlockItem> KRYPTON_GLASS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(KRYPTON_GLASS);
    public static final DeferredBlock<IronBarsBlock> KRYPTON_GLASS_PANE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "krypton_glass_pane", IronBarsBlock::new, glass());
    public static final DeferredItem<BlockItem> KRYPTON_GLASS_PANE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(KRYPTON_GLASS_PANE);

    static {
        for (String colour : COLOURS) {
            DeferredBlock<NeonTubeBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock("neon_tube_" + colour,
                NeonTubeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.3f).sound(SoundType.GLASS)
                    .noOcclusion().noCollission().lightLevel(s -> 12).isValidSpawn((s, l, p, e) -> false)
                    .isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false));
            TUBES.put(colour, block);
            ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    private NeonTubes() {}

    private static List<String> colours() {
        List<String> out = new ArrayList<>();
        for (DyeColor dye : DyeColor.values())
            out.add(dye.getName());
        out.add("krypton");
        out.add("xenon");
        return List.copyOf(out);
    }

    private static BlockBehaviour.Properties glass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6f).sound(SoundType.GLASS)
            .noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
            .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
    }

    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(new ItemStack(GLASS_TUBE.get()));
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(new ItemStack(item.get()));
        items.add(new ItemStack(KRYPTON_GLASS_ITEM.get()));
        items.add(new ItemStack(KRYPTON_GLASS_PANE_ITEM.get()));
        return items;
    }
}
