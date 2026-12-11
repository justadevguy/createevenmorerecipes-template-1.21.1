package com.more_recipes.even_more_recipes.homestead.storage;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

/**
 * H8 Outpost Storage & Fluids: Wooden Cask, Brass Spigot, Grain Bin, and Chalk-Label Crate.
 */
public final class HomesteadStorage {

    private HomesteadStorage() {}

    public static final DeferredBlock<WoodenCaskBlock> WOODEN_CASK =
        CreateEvenMoreRecipes.BLOCKS.register("wooden_cask",
            () -> new WoodenCaskBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> WOODEN_CASK_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("wooden_cask",
            () -> new BlockItem(WOODEN_CASK.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenCaskBlockEntity>> WOODEN_CASK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("wooden_cask",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new WoodenCaskBlockEntity(HomesteadStorage.WOODEN_CASK_BE.get(), pos, state),
                WOODEN_CASK.get()).build(null));

    public static final DeferredBlock<BrassSpigotBlock> BRASS_SPIGOT =
        CreateEvenMoreRecipes.BLOCKS.register("brass_spigot",
            () -> new BrassSpigotBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredItem<BlockItem> BRASS_SPIGOT_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("brass_spigot",
            () -> new BlockItem(BRASS_SPIGOT.get(), new Item.Properties()));

    public static final DeferredBlock<GrainBinBlock> GRAIN_BIN =
        CreateEvenMoreRecipes.BLOCKS.register("grain_bin",
            () -> new GrainBinBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> GRAIN_BIN_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("grain_bin",
            () -> new BlockItem(GRAIN_BIN.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrainBinBlockEntity>> GRAIN_BIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("grain_bin",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new GrainBinBlockEntity(HomesteadStorage.GRAIN_BIN_BE.get(), pos, state),
                GRAIN_BIN.get()).build(null));

    public static final DeferredBlock<ChalkCrateBlock> CHALK_CRATE =
        CreateEvenMoreRecipes.BLOCKS.register("chalk_crate",
            () -> new ChalkCrateBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> CHALK_CRATE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("chalk_crate",
            () -> new BlockItem(CHALK_CRATE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChalkCrateBlockEntity>> CHALK_CRATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("chalk_crate",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ChalkCrateBlockEntity(HomesteadStorage.CHALK_CRATE_BE.get(), pos, state),
                CHALK_CRATE.get()).build(null));

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WOODEN_CASK_BE.get(), (be, s) -> be.tank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GRAIN_BIN_BE.get(), (be, s) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHALK_CRATE_BE.get(), (be, s) -> be.inv());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(WOODEN_CASK_ITEM.toStack());
        items.add(BRASS_SPIGOT_ITEM.toStack());
        items.add(GRAIN_BIN_ITEM.toStack());
        items.add(CHALK_CRATE_ITEM.toStack());
    }
}
