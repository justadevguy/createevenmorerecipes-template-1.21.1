package com.more_recipes.even_more_recipes.gemworks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem.Kind;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * What gems are for (Gemworks chat 3): per gem (four vanilla, five lab) a Cabochon, a Brilliant and a Flawless Brilliant
 * cut at the Lapidary Bench, a Gem Lamp and Gem Glass; per lens gem (ruby, sapphire, topaz, diamond) a Gem Lens ground in
 * the Optics Bench and a Gem Lens Kit, a Machine Upgrade of kind {@link Kind#LENS}. All plain table-driven items and
 * blocks, so loops register them; the numbers are in {@code tools/gemworks/gemworks_table.py} and must match.
 */
public final class GemUses {

    /** The nine gems that can be cut (the vanilla four use {@code c:gems/<id>} as the Bench's input). */
    public static final List<String> IDS =
        List.of("diamond", "emerald", "amethyst", "quartz", "ruby", "sapphire", "topaz", "peridot", "opal");
    /** The gems that make a lens (and a lens kit). */
    public static final List<String> LENS_IDS = List.of("ruby", "sapphire", "topaz", "diamond");
    public static final List<String> CUT_KINDS = List.of("cabochon", "brilliant", "flawless_brilliant");

    /** Gem Lamp light level. */
    public static final int LAMP_LIGHT = 13;

    /** Lens kit numbers: speed factor, stress factor (kind LENS, one per machine). */
    private static final Map<String, float[]> KITS = Map.of("ruby", new float[] {1.6f, 1.30f},
        "sapphire", new float[] {1.2f, 0.80f}, "topaz", new float[] {1.4f, 1.0f}, "diamond", new float[] {1.8f, 0.85f});
    private static final Map<String, MapColor> COLOURS = Map.of("diamond", MapColor.DIAMOND, "emerald", MapColor.EMERALD,
        "amethyst", MapColor.COLOR_PURPLE, "quartz", MapColor.QUARTZ, "ruby", MapColor.CRIMSON_NYLIUM, "sapphire", MapColor.LAPIS,
        "topaz", MapColor.GOLD, "peridot", MapColor.COLOR_LIGHT_GREEN, "opal", MapColor.TERRACOTTA_WHITE);

    /** Cut stones by id: {@code <gem>_cabochon}, {@code <gem>_brilliant}, {@code <gem>_flawless_brilliant}. */
    public static final Map<String, DeferredItem<Item>> CUTS = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<Block>> LAMP = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> LAMP_ITEM = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<Block>> GLASS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> GLASS_ITEM = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> LENS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<MachineUpgradeItem>> KIT = new LinkedHashMap<>();

    static {
        for (String id : IDS) {
            for (String kind : CUT_KINDS)
                CUTS.put(id + "_" + kind, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id + "_" + kind));
            MapColor colour = COLOURS.get(id);
            DeferredBlock<Block> lamp = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(id + "_lamp",
                BlockBehaviour.Properties.of().mapColor(colour).strength(0.6f).sound(SoundType.GLASS)
                    .lightLevel(state -> LAMP_LIGHT));
            LAMP.put(id, lamp);
            LAMP_ITEM.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(lamp));
            DeferredBlock<Block> glass = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_glass", TransparentBlock::new,
                BlockBehaviour.Properties.of().mapColor(colour).strength(0.4f).sound(SoundType.GLASS).noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .isRedstoneConductor((state, level, pos) -> false));
            GLASS.put(id, glass);
            GLASS_ITEM.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(glass));
        }
        for (String id : LENS_IDS) {
            LENS.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id + "_lens"));
            float[] numbers = KITS.get(id);
            KIT.put(id, CreateEvenMoreRecipes.ITEMS.registerItem(id + "_lens_kit",
                props -> new MachineUpgradeItem(props.stacksTo(16), Kind.LENS, numbers[0], numbers[1], 0, false)));
        }
    }

    private GemUses() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** Creative tab rows, per gem: its three cuts, the lamp and the glass; then the lenses and their kits. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> out = new ArrayList<>();
        for (String id : IDS) {
            for (String kind : CUT_KINDS)
                out.add(CUTS.get(id + "_" + kind).toStack());
            out.add(LAMP_ITEM.get(id).toStack());
            out.add(GLASS_ITEM.get(id).toStack());
        }
        for (String id : LENS_IDS) {
            out.add(LENS.get(id).toStack());
            out.add(KIT.get(id).toStack());
        }
        return out;
    }
}
