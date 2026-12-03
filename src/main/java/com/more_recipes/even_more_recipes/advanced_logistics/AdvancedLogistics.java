package com.more_recipes.even_more_recipes.advanced_logistics;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlockEntity;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlockItem;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLinkBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLinkBlockEntity;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Advanced logistics blocks, all crafted with the Logistics Mechanism: subclasses of Create's blocks with their own
 * block entity types, widened where Create checks for its own block (see the mixins named in each class).
 */
public final class AdvancedLogistics {

    // Advanced Display Link: Create's Display Link with 4x the reach to its target (see links/AdvancedDisplayLink).
    public static final DeferredBlock<AdvancedDisplayLinkBlock> ADVANCED_DISPLAY_LINK = BLOCKS.registerBlock(
        "advanced_display_link",
        AdvancedDisplayLinkBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_PURPLE));

    public static final DeferredItem<AdvancedDisplayLinkBlockItem> ADVANCED_DISPLAY_LINK_ITEM = ITEMS.registerItem(
        "advanced_display_link",
        props -> new AdvancedDisplayLinkBlockItem(ADVANCED_DISPLAY_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedDisplayLinkBlockEntity>> ADVANCED_DISPLAY_LINK_BE =
        BLOCK_ENTITY_TYPES.register("advanced_display_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedDisplayLinkBlockEntity(AdvancedLogistics.ADVANCED_DISPLAY_LINK_BE.get(), pos, state),
                ADVANCED_DISPLAY_LINK.get()).build(null));

    // Advanced Redstone Link: no range limit within a dimension (see links/AdvancedRedstoneLink).
    public static final DeferredBlock<AdvancedRedstoneLinkBlock> ADVANCED_REDSTONE_LINK = BLOCKS.registerBlock(
        "advanced_redstone_link",
        AdvancedRedstoneLinkBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.COLOR_PURPLE).forceSolidOn());

    public static final DeferredItem<TooltipBlockItem> ADVANCED_REDSTONE_LINK_ITEM = ITEMS.registerItem(
        "advanced_redstone_link",
        props -> new TooltipBlockItem(ADVANCED_REDSTONE_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedRedstoneLinkBlockEntity>> ADVANCED_REDSTONE_LINK_BE =
        BLOCK_ENTITY_TYPES.register("advanced_redstone_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedRedstoneLinkBlockEntity(AdvancedLogistics.ADVANCED_REDSTONE_LINK_BE.get(), pos, state),
                ADVANCED_REDSTONE_LINK.get()).build(null));

    private AdvancedLogistics() {}

    /** Called from the mod constructor; loading this class adds the entries above to the shared registers in time. */
    public static void register(IEventBus modEventBus) {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ADVANCED_DISPLAY_LINK_ITEM, ADVANCED_REDSTONE_LINK_ITEM);
    }
}
