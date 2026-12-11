package com.more_recipes.even_more_recipes.fluids2.mending;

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

/** Holder of the Mending Bath (Fluid Expansion II X5, Line 10). */
public final class Mending {

    public static final DeferredBlock<MendingBathBlock> MENDING_BATH = CreateEvenMoreRecipes.BLOCKS.registerBlock("mending_bath",
        MendingBathBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> MENDING_BATH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MENDING_BATH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MendingBathBlockEntity>> MENDING_BATH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("mending_bath", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MendingBathBlockEntity(Mending.MENDING_BATH_BE.get(), pos, state), MENDING_BATH.get()).build(null));

    private Mending() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<MendingBathBlockEntity> type = MENDING_BATH_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(MENDING_BATH_ITEM.toStack());
    }
}
