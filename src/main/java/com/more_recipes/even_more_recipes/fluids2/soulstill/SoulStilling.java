package com.more_recipes.even_more_recipes.fluids2.soulstill;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.ChemRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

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

/** Holder of the Soul Still (Fluid Expansion II X5, Line 10): blocks, block entity types, the {@code soul_distilling} type, and the Soul Oil Lantern. */
public final class SoulStilling {

    public static final WorkshopRecipeType SOUL_DISTILLING =
        WorkshopRecipeType.create("soul_distilling", params -> new ChemRecipe(SoulStilling.SOUL_DISTILLING, params, true));

    private static BlockBehaviour.Properties still() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4f, 8f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<SoulStillBlock> SOUL_STILL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "soul_still", props -> new SoulStillBlock(props, false, () -> SoulStilling.SOUL_STILL_BE.get()), still());
    public static final DeferredItem<BlockItem> SOUL_STILL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SOUL_STILL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulStillBlockEntity>> SOUL_STILL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("soul_still", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SoulStillBlockEntity(SoulStilling.SOUL_STILL_BE.get(), pos, state, false),
            SOUL_STILL.get()).build(null));

    public static final DeferredBlock<SoulStillBlock> COMPRESSED_SOUL_STILL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_soul_still", props -> new SoulStillBlock(props, true, () -> SoulStilling.COMPRESSED_SOUL_STILL_BE.get()), still());
    public static final DeferredItem<BlockItem> COMPRESSED_SOUL_STILL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_SOUL_STILL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulStillBlockEntity>> COMPRESSED_SOUL_STILL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_soul_still", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SoulStillBlockEntity(SoulStilling.COMPRESSED_SOUL_STILL_BE.get(), pos, state, true),
            COMPRESSED_SOUL_STILL.get()).build(null));

    public static final DeferredBlock<SoulOilLanternBlock> SOUL_OIL_LANTERN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "soul_oil_lantern", SoulOilLanternBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
            .strength(1.5f).sound(SoundType.LANTERN).noOcclusion().lightLevel(state -> state.getValue(SoulOilLanternBlock.LIT) ? 10 : 0));
    public static final DeferredItem<BlockItem> SOUL_OIL_LANTERN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SOUL_OIL_LANTERN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulOilLanternBlockEntity>> SOUL_OIL_LANTERN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("soul_oil_lantern", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SoulOilLanternBlockEntity(SoulStilling.SOUL_OIL_LANTERN_BE.get(), pos, state),
            SOUL_OIL_LANTERN.get()).build(null));

    private SoulStilling() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(SOUL_STILL.get(), Brewing.DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_SOUL_STILL.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<SoulStillBlockEntity> type : List.of(SOUL_STILL_BE.get(), COMPRESSED_SOUL_STILL_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SOUL_OIL_LANTERN_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SOUL_STILL_ITEM.toStack(), COMPRESSED_SOUL_STILL_ITEM.toStack(), SOUL_OIL_LANTERN_ITEM.toStack());
    }
}
