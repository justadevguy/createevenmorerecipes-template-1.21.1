package com.more_recipes.even_more_recipes.frontier.catwalk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * FR17: Catwalks in four materials (Andesite, Copper, Brass, Galvanized). Each has a Catwalk (grate floor with
 * automatic, wrench-toggled railings), Catwalk Stairs and a Catwalk Railing. No client class: the models declare the
 * cutout render type themselves. See {@code guide/systems/frontier.md}.
 */
public final class Catwalks {

    public enum Material {
        ANDESITE("andesite", MapColor.STONE),
        COPPER("copper", MapColor.COLOR_ORANGE),
        BRASS("brass", MapColor.GOLD),
        GALVANIZED("galvanized", MapColor.COLOR_LIGHT_BLUE);

        public final String id;
        public final MapColor color;

        Material(String id, MapColor color) {
            this.id = id;
            this.color = color;
        }
    }

    /** The three blocks (and their items) of one material. */
    public record Set(DeferredBlock<Block> catwalk, DeferredBlock<Block> stairs, DeferredBlock<Block> railing,
                      DeferredItem<BlockItem> catwalkItem, DeferredItem<BlockItem> stairsItem,
                      DeferredItem<BlockItem> railingItem) {}

    public static final List<Set> SETS = new ArrayList<>();

    static {
        for (Material m : Material.values()) {
            DeferredBlock<Block> catwalk = block(m.id + "_catwalk", m, () -> new CatwalkBlock(props(m)));
            DeferredBlock<Block> stairs = block(m.id + "_catwalk_stairs", m, () -> new CatwalkStairsBlock(props(m)));
            DeferredBlock<Block> railing = block(m.id + "_catwalk_railing", m, () -> new CatwalkRailingBlock(props(m)));
            SETS.add(new Set(catwalk, stairs, railing,
                CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(catwalk),
                CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(stairs),
                CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(railing)));
        }
    }

    private Catwalks() {}

    private static DeferredBlock<Block> block(String name, Material m, Supplier<Block> factory) {
        return CreateEvenMoreRecipes.BLOCKS.register(name, factory);
    }

    private static BlockBehaviour.Properties props(Material m) {
        return BlockBehaviour.Properties.of().mapColor(m.color).strength(2.5F, 4.0F).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion().isValidSpawn((s, l, p, e) -> false)
            .isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
    }

    /** Called from {@code Frontier.init()}: loading the class registers the blocks and items. */
    public static void init() {}

    /** Creative tab entries, in order: per material catwalk, stairs, railing. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Set s : SETS) {
            items.add(s.catwalkItem().toStack());
            items.add(s.stairsItem().toStack());
            items.add(s.railingItem().toStack());
        }
        return items;
    }
}
