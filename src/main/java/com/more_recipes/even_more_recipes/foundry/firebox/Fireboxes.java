package com.more_recipes.even_more_recipes.foundry.firebox;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Foundry stage F3: the Coke Firebox, a Coke-burning Basin / boiler heater (see {@code guide/systems/foundry.md}). */
public final class Fireboxes {

    public static final DeferredBlock<CokeFireboxBlock> COKE_FIREBOX = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "coke_firebox", CokeFireboxBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops()
            .lightLevel(state -> CokeFireboxBlock.isLit(state) ? 13 : 0));
    public static final DeferredItem<BlockItem> COKE_FIREBOX_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COKE_FIREBOX);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CokeFireboxBlockEntity>> COKE_FIREBOX_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("coke_firebox",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CokeFireboxBlockEntity(Fireboxes.COKE_FIREBOX_BE.get(), pos, state),
                COKE_FIREBOX.get()).build(null));

    private Fireboxes() {}

    /** Loading the class adds the block, item and block entity type to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}: a lit Firebox heats a boiler like a Kindled (1) or Seething (2) Blaze Burner. */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(COKE_FIREBOX.get(), (level, pos, state) -> {
            HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            return heat == HeatLevel.SEETHING ? 2 : heat == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT;
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COKE_FIREBOX_BE.get(), (be, side) -> be.itemHandler());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(COKE_FIREBOX_ITEM.get()));
    }
}
