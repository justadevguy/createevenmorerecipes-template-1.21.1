package com.more_recipes.even_more_recipes.fluids2.fertigation;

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

/** Holder of the Fertigation Manifold (Fluid Expansion II X4, Line 5): Cast Iron, no shaft. */
public final class Fertigation {

    public static final DeferredBlock<FertigationManifoldBlock> MANIFOLD = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fertigation_manifold", FertigationManifoldBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
            .strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> MANIFOLD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MANIFOLD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FertigationManifoldBlockEntity>> MANIFOLD_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fertigation_manifold", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FertigationManifoldBlockEntity(Fertigation.MANIFOLD_BE.get(), pos, state), MANIFOLD.get())
            .build(null));

    private Fertigation() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MANIFOLD_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(MANIFOLD_ITEM.toStack());
    }
}
