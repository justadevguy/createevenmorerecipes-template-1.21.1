package com.more_recipes.even_more_recipes.ironworks.decor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration for Iron Works I16 Decor & Traps.
 */
public final class IronWorksDecor {

    private IronWorksDecor() {}

    private static BlockBehaviour.Properties metalProps() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(4.0f, 10.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<FenceBlock> CAST_IRON_FENCE =
        CreateEvenMoreRecipes.BLOCKS.register("cast_iron_fence",
            () -> new FenceBlock(metalProps().noOcclusion()));

    public static final DeferredItem<BlockItem> CAST_IRON_FENCE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("cast_iron_fence",
            () -> new BlockItem(CAST_IRON_FENCE.get(), new Item.Properties()));

    public static final DeferredBlock<CastIronLamppostBlock> CAST_IRON_LAMPPOST =
        CreateEvenMoreRecipes.BLOCKS.register("cast_iron_lamppost",
            () -> new CastIronLamppostBlock(metalProps().noOcclusion().lightLevel(s -> 14)));

    public static final DeferredItem<BlockItem> CAST_IRON_LAMPPOST_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("cast_iron_lamppost",
            () -> new BlockItem(CAST_IRON_LAMPPOST.get(), new Item.Properties()));

    public static final DeferredBlock<CastIronFireEscapeBlock> CAST_IRON_FIRE_ESCAPE =
        CreateEvenMoreRecipes.BLOCKS.register("cast_iron_fire_escape",
            () -> new CastIronFireEscapeBlock(metalProps().noOcclusion()));

    public static final DeferredItem<BlockItem> CAST_IRON_FIRE_ESCAPE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("cast_iron_fire_escape",
            () -> new BlockItem(CAST_IRON_FIRE_ESCAPE.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ENAMELLED_CAST_IRON_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.register("enamelled_cast_iron_block",
            () -> new Block(metalProps()));

    public static final DeferredItem<BlockItem> ENAMELLED_CAST_IRON_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("enamelled_cast_iron_block",
            () -> new BlockItem(ENAMELLED_CAST_IRON_BLOCK.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ENAMELLED_CAST_IRON_BLOCK_RED =
        CreateEvenMoreRecipes.BLOCKS.register("enamelled_cast_iron_block_red",
            () -> new Block(metalProps()));

    public static final DeferredItem<BlockItem> ENAMELLED_CAST_IRON_BLOCK_RED_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("enamelled_cast_iron_block_red",
            () -> new BlockItem(ENAMELLED_CAST_IRON_BLOCK_RED.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ENAMELLED_CAST_IRON_BLOCK_BLUE =
        CreateEvenMoreRecipes.BLOCKS.register("enamelled_cast_iron_block_blue",
            () -> new Block(metalProps()));

    public static final DeferredItem<BlockItem> ENAMELLED_CAST_IRON_BLOCK_BLUE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("enamelled_cast_iron_block_blue",
            () -> new BlockItem(ENAMELLED_CAST_IRON_BLOCK_BLUE.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ENAMELLED_CAST_IRON_BLOCK_GREEN =
        CreateEvenMoreRecipes.BLOCKS.register("enamelled_cast_iron_block_green",
            () -> new Block(metalProps()));

    public static final DeferredItem<BlockItem> ENAMELLED_CAST_IRON_BLOCK_GREEN_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("enamelled_cast_iron_block_green",
            () -> new BlockItem(ENAMELLED_CAST_IRON_BLOCK_GREEN.get(), new Item.Properties()));

    public static final DeferredBlock<NapalmSprayerBlock> NAPALM_SPRAYER =
        CreateEvenMoreRecipes.BLOCKS.register("napalm_sprayer",
            () -> new NapalmSprayerBlock(metalProps()));

    public static final DeferredItem<BlockItem> NAPALM_SPRAYER_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("napalm_sprayer",
            () -> new BlockItem(NAPALM_SPRAYER.get(), new Item.Properties()));

    public static final DeferredBlock<AcidSpillTrapBlock> ACID_SPILL_TRAP =
        CreateEvenMoreRecipes.BLOCKS.register("acid_spill_trap",
            () -> new AcidSpillTrapBlock(metalProps().noOcclusion()));

    public static final DeferredItem<BlockItem> ACID_SPILL_TRAP_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("acid_spill_trap",
            () -> new BlockItem(ACID_SPILL_TRAP.get(), new Item.Properties()));

    public static void init() {
        // Class-loading triggers static DeferredRegister registrations
    }

    public static void commonSetup() {
        for (DeferredItem<BlockItem> item : List.of(
            CAST_IRON_FENCE_ITEM,
            CAST_IRON_LAMPPOST_ITEM,
            CAST_IRON_FIRE_ESCAPE_ITEM,
            ENAMELLED_CAST_IRON_BLOCK_ITEM,
            ENAMELLED_CAST_IRON_BLOCK_RED_ITEM,
            ENAMELLED_CAST_IRON_BLOCK_BLUE_ITEM,
            ENAMELLED_CAST_IRON_BLOCK_GREEN_ITEM,
            NAPALM_SPRAYER_ITEM,
            ACID_SPILL_TRAP_ITEM
        )) {
            TooltipModifier.REGISTRY.register(item.get(),
                new ItemDescription.Modifier(item.get(), Palette.STANDARD_CREATE));
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            new ItemStack(CAST_IRON_FENCE_ITEM.get()),
            new ItemStack(CAST_IRON_LAMPPOST_ITEM.get()),
            new ItemStack(CAST_IRON_FIRE_ESCAPE_ITEM.get()),
            new ItemStack(ENAMELLED_CAST_IRON_BLOCK_ITEM.get()),
            new ItemStack(ENAMELLED_CAST_IRON_BLOCK_RED_ITEM.get()),
            new ItemStack(ENAMELLED_CAST_IRON_BLOCK_BLUE_ITEM.get()),
            new ItemStack(ENAMELLED_CAST_IRON_BLOCK_GREEN_ITEM.get()),
            new ItemStack(NAPALM_SPRAYER_ITEM.get()),
            new ItemStack(ACID_SPILL_TRAP_ITEM.get())
        );
    }
}
