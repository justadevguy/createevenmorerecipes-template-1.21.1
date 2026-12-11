package com.more_recipes.even_more_recipes.ironworks.depot;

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
 * I14: Fluid Depot — Canister / Jerrycan filler.
 */
public final class FluidDepots {

    public static final DeferredBlock<FluidDepotBlock> FLUID_DEPOT = CreateEvenMoreRecipes.BLOCKS.register(
        "fluid_depot",
        () -> new FluidDepotBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.5f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final DeferredItem<BlockItem> FLUID_DEPOT_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "fluid_depot",
        () -> new BlockItem(FLUID_DEPOT.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidDepotBlockEntity>> FLUID_DEPOT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(
            "fluid_depot",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new FluidDepotBlockEntity(FluidDepots.FLUID_DEPOT_BE.get(), pos, state),
                FLUID_DEPOT.get()).build(null));

    private FluidDepots() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_DEPOT_BE.get(),
            (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FLUID_DEPOT_BE.get(),
            (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(FLUID_DEPOT_ITEM.get()));
    }
}
