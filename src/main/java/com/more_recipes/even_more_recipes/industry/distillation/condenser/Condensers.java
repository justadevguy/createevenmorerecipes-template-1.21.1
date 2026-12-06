package com.more_recipes.even_more_recipes.industry.distillation.condenser;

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
 * The Condenser Segment ({@code distillation_condenser}): a Distillation Tower level with a Coolant tank that speeds
 * the tower up, see {@link DistillationCondenserBlockEntity}. Hooked into {@code Industry} with one line per method.
 */
public final class Condensers {

    public static final DeferredBlock<DistillationCondenserBlock> CONDENSER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "distillation_condenser", DistillationCondenserBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> CONDENSER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CONDENSER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DistillationCondenserBlockEntity>> CONDENSER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("distillation_condenser", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DistillationCondenserBlockEntity(Condensers.CONDENSER_BE.get(), pos, state),
            CONDENSER.get()).build(null));

    private Condensers() {}

    /** From {@code Industry.init()}: loading the class registers the block, item and block entity. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CONDENSER_BE.get(), (be, side) -> be.condenserFluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CONDENSER_ITEM.toStack());
    }
}
