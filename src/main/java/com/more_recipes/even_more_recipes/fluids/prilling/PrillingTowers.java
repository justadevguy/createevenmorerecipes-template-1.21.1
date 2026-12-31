package com.more_recipes.even_more_recipes.fluids.prilling;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.TowerSegmentBlock;

import com.more_recipes.even_more_recipes.util.BlockKit;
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

/** Holder of the Prilling Tower (S6): the base and its segment. Recipe type: {@code ChemRecipe.Kind.PRILLING}. */
public final class PrillingTowers {

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    public static final DeferredBlock<ChemBlock<PrillingTowerBlockEntity>> BASE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("prilling_tower",
            props -> new ChemBlock<>(props, PrillingTowerBlockEntity.class, () -> PrillingTowers.BE.get()), properties());
    public static final DeferredItem<BlockItem> BASE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BASE);
    public static final DeferredBlock<TowerSegmentBlock> SEGMENT =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("prilling_tower_segment",
            props -> new TowerSegmentBlock(props,
                state -> state.is(PrillingTowers.BASE.get()) || state.is(PrillingTowers.COMPRESSED.block().get())
                    || state.is(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.PRILLING_TOWER.block().get())), properties());
    public static final DeferredItem<BlockItem> SEGMENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEGMENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PrillingTowerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("prilling_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PrillingTowerBlockEntity(PrillingTowers.BE.get(), pos, state, false), BASE.get()).build(null));

    public static final BlockKit<ChemBlock<PrillingTowerBlockEntity>, PrillingTowerBlockEntity> COMPRESSED =
        BlockKit.block("compressed_prilling_tower",
                props -> new ChemBlock<>(props, PrillingTowerBlockEntity.class, () -> PrillingTowers.COMPRESSED.type()),
                properties())
            .<PrillingTowerBlockEntity>entity((type, pos, state) -> new PrillingTowerBlockEntity(type, pos, state, true))
            .items(be -> be.core().itemHandler).fluids(be -> be.core().fluidHandler);

    private PrillingTowers() {}

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.core().itemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(BASE_ITEM.toStack(), COMPRESSED.stack(), SEGMENT_ITEM.toStack());
    }
}
