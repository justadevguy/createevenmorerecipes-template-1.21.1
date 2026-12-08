package com.more_recipes.even_more_recipes.quartz.prismatic;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Prismatic stage of the Quartz update (Q13): the Prism, the Prism Lamp and the Prismatic Mechanism (sequenced
 * assembly on a Network Mechanism, see {@code recipe/sequenced_assembly/quartz_machines/}). Loading the class adds
 * its entries to the shared registers. Guide: quartz.md.
 */
public final class Prismatic {

    /** Colours a lit Prism Lamp cycles through (blockstate {@code color} 0-6). */
    public static final int COLORS = 7;

    /** Tint of each colour: red, orange, yellow, green, cyan, blue, violet. */
    public static final int[] TINTS = {0xFF4040, 0xFF9A30, 0xFFE840, 0x50E060, 0x40E0E0, 0x4A70FF, 0xB050FF};

    public static final DeferredItem<Item> PRISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("prism");

    public static final DeferredBlock<PrismLampBlock> PRISM_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "prism_lamp", PrismLampBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP)
            .lightLevel(state -> state.getValue(PrismLampBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> PRISM_LAMP_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PRISM_LAMP);

    // Prismatic Mechanism (recipe/sequenced_assembly/quartz_machines/prismatic_mechanism.json).
    public static final DeferredItem<Item> PRISMATIC_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("prismatic_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_PRISMATIC_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_prismatic_mechanism", SequencedAssemblyItem::new,
            new Item.Properties().stacksTo(1));

    private Prismatic() {}

    /** Called from {@code CreateEvenMoreRecipes}: loading the class adds the entries to our registers. */
    public static void init() {}

    /** Creative tab entries, in order (the incomplete item is not listed). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(PRISM.toStack());
        items.add(PRISM_LAMP_ITEM.toStack());
        items.add(PRISMATIC_MECHANISM.toStack());
        return items;
    }
}
