package com.more_recipes.even_more_recipes.homestead.herbalism;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H7 Herbalism & Tool Maintenance: Herbalist's Mortar & Pestle, and Whetstone Bench.
 */
public final class HomesteadHerbalism {

    private HomesteadHerbalism() {}

    public static final DeferredItem<MortarAndPestleItem> MORTAR_AND_PESTLE =
        CreateEvenMoreRecipes.ITEMS.register("mortar_and_pestle",
            () -> new MortarAndPestleItem(new Item.Properties().stacksTo(1)));

    public static final DeferredBlock<WhetstoneBenchBlock> WHETSTONE_BENCH =
        CreateEvenMoreRecipes.BLOCKS.register("whetstone_bench",
            () -> new WhetstoneBenchBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE).strength(2.0f).sound(SoundType.STONE).noOcclusion()));
    public static final DeferredItem<BlockItem> WHETSTONE_BENCH_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("whetstone_bench",
            () -> new BlockItem(WHETSTONE_BENCH.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WhetstoneBenchBlockEntity>> WHETSTONE_BENCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("whetstone_bench",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new WhetstoneBenchBlockEntity(HomesteadHerbalism.WHETSTONE_BENCH_BE.get(), pos, state),
                WHETSTONE_BENCH.get()).build(null));

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(WHETSTONE_BENCH.get(), () -> 4.0);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(MORTAR_AND_PESTLE.toStack());
        items.add(WHETSTONE_BENCH_ITEM.toStack());
    }
}
