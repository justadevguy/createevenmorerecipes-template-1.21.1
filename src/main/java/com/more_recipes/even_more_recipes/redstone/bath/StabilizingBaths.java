package com.more_recipes.even_more_recipes.redstone.bath;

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

/** R5 Stabilizing Bath: block, item and block entity type (see {@link StabilizingBathBlockEntity}). */
public final class StabilizingBaths {

    public static final DeferredBlock<StabilizingBathBlock> BATH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "stabilizing_bath", StabilizingBathBlock::new,
        // noOcclusion: the tub is open on top.
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 7f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> BATH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BATH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StabilizingBathBlockEntity>> BATH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("stabilizing_bath", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StabilizingBathBlockEntity(StabilizingBaths.BATH_BE.get(), pos, state), BATH.get()).build(null));

    private StabilizingBaths() {}

    /** Called from the mod constructor: loading the class adds the block, item and block entity type. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BATH_BE.get(), (be, side) -> be.itemHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BATH_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(BATH_ITEM.toStack());
    }
}
