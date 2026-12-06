package com.more_recipes.even_more_recipes.industry.distillation.valve;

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

/**
 * Registration of the Draw-off Valve Segment ({@link DrawOffValveBlock}), a Distillation Column level with a valve on
 * its front. Hooked into {@code Industry} with one line per method, after the matching Distillation line.
 */
public final class DrawOffValves {

    public static final DeferredBlock<DrawOffValveBlock> VALVE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "distillation_valve", DrawOffValveBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> VALVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VALVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrawOffValveBlockEntity>> VALVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("distillation_valve", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DrawOffValveBlockEntity(DrawOffValves.VALVE_BE.get(), pos, state), VALVE.get()).build(null));

    private DrawOffValves() {}

    /** From {@code Industry.init()}: loading the class registers the block, item and block entity type. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VALVE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(VALVE_ITEM.toStack());
    }
}
