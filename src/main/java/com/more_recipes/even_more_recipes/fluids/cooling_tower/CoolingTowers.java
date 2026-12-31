package com.more_recipes.even_more_recipes.fluids.cooling_tower;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.TowerSegmentBlock;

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

/** Holder of the Cooling Tower (S7): the base and its segment. */
public final class CoolingTowers {

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion();
    }

    public static final DeferredBlock<CoolingTowerBlock> BASE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("cooling_tower", CoolingTowerBlock::new, properties());
    public static final DeferredItem<BlockItem> BASE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BASE);
    public static final DeferredBlock<TowerSegmentBlock> SEGMENT =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("cooling_tower_segment",
            props -> new TowerSegmentBlock(props, state -> state.is(CoolingTowers.BASE.get())), properties());
    public static final DeferredItem<BlockItem> SEGMENT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SEGMENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingTowerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cooling_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CoolingTowerBlockEntity(CoolingTowers.BE.get(), pos, state), BASE.get()).build(null));

    private CoolingTowers() {}

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.fluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(BASE_ITEM.toStack(), SEGMENT_ITEM.toStack());
    }
}
