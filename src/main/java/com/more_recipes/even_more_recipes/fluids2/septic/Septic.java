package com.more_recipes.even_more_recipes.fluids2.septic;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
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

/** Holder of the Septic Inlet (Fluid Expansion II X4, Line 5): Cast Iron. Nature does not produce Sewage; this does. */
public final class Septic {

    /** Items the inlet digests into Sewage ({@code data/createevenmorerecipes/tags/item/septic_waste.json}). */
    public static final TagKey<Item> WASTE = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "septic_waste"));

    public static final DeferredBlock<SepticInletBlock> INLET = CreateEvenMoreRecipes.BLOCKS.registerBlock("septic_inlet",
        SepticInletBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> INLET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INLET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SepticInletBlockEntity>> INLET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("septic_inlet", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SepticInletBlockEntity(Septic.INLET_BE.get(), pos, state), INLET.get()).build(null));

    private Septic() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<SepticInletBlockEntity> type = INLET_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(INLET_ITEM.toStack());
    }
}
