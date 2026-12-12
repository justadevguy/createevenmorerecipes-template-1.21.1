package com.more_recipes.even_more_recipes.foundry.stove;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Registration of the Hot Blast Stove (see {@link HotBlastStoveBlockEntity}). */
public final class HotBlastStoves {

    public static final DeferredBlock<HotBlastStoveBlock> HOT_BLAST_STOVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "hot_blast_stove", HotBlastStoveBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.5f, 6f).sound(SoundType.STONE)
            .noOcclusion().requiresCorrectToolForDrops().lightLevel(state -> state.getValue(HotBlastStoveBlock.LIT) ? 12 : 0));
    public static final DeferredItem<BlockItem> HOT_BLAST_STOVE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HOT_BLAST_STOVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HotBlastStoveBlockEntity>> HOT_BLAST_STOVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("hot_blast_stove", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HotBlastStoveBlockEntity(HotBlastStoves.HOT_BLAST_STOVE_BE.get(), pos, state),
            HOT_BLAST_STOVE.get()).build(null));

    private HotBlastStoves() {}

    /** Called from {@code Foundry.init()}: loading the class adds the block, item and block entity. */
    public static void init() {}

    /** Coke in and Coke Oven Gas / Fuel Gas in, from every side but the front. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HOT_BLAST_STOVE_BE.get(), (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HOT_BLAST_STOVE_BE.get(), (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(HOT_BLAST_STOVE_ITEM.toStack());
    }
}
