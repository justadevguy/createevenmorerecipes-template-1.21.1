package com.more_recipes.even_more_recipes.steelvariants;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Steel Variants, chat 8: the Armour Steel blocks with code of their own (the rest comes from the tables). */
public final class Armour {

    public static final DeferredBlock<BulkheadDoorBlock> BULKHEAD_DOOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("bulkhead_door",
        BulkheadDoorBlock::new, properties().noOcclusion().strength(20.0f, 1200.0f));
    public static final DeferredItem<BlockItem> BULKHEAD_DOOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BULKHEAD_DOOR);

    public static final BlockKit<PackageCatcherBlock, PackageCatcherBlockEntity> CATCHER = BlockKit
        .block("impact_package_catcher", p -> new PackageCatcherBlock(p, () -> Armour.CATCHER.type()), properties().noOcclusion())
        .entity(PackageCatcherBlockEntity::new)
        .device()
        .tab();

    private Armour() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_GREEN)
            .strength(6.0f, 12.0f).requiresCorrectToolForDrops();
    }

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(BULKHEAD_DOOR_ITEM.get()));
    }
}
