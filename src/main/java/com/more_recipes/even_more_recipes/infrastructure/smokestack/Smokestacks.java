package com.more_recipes.even_more_recipes.infrastructure.smokestack;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Infrastructure stage I8: the Smokestack (Cast Iron) and the Compressed Smokestack (Blazesteel). A column of them on
 * top of a furnace, stove, oven, firebox or crucible gives it a draft: faster heat-up and less fuel
 * ({@link SmokestackDraft}). See {@code guide/systems/infrastructure.md}.
 */
public final class Smokestacks {

    public static final DeferredBlock<SmokestackBlock> SMOKESTACK = BLOCKS.registerBlock(
        "smokestack", p -> new SmokestackBlock(p, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 6f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> SMOKESTACK_ITEM = ITEMS.registerSimpleBlockItem(SMOKESTACK);

    public static final DeferredBlock<SmokestackBlock> COMPRESSED_SMOKESTACK = BLOCKS.registerBlock(
        "compressed_smokestack", p -> new SmokestackBlock(p, true),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(5f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> COMPRESSED_SMOKESTACK_ITEM =
        ITEMS.registerSimpleBlockItem(COMPRESSED_SMOKESTACK);

    private Smokestacks() {}

    /** Loading the class adds the blocks and items to our registers. */
    public static void init() {}

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(SMOKESTACK_ITEM.get()));
        items.add(new ItemStack(COMPRESSED_SMOKESTACK_ITEM.get()));
    }
}
