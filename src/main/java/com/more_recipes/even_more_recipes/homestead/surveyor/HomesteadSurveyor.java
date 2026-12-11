package com.more_recipes.even_more_recipes.homestead.surveyor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H12 Surveyor's Kit: Surveyor's Transit and Cave Chalk.
 */
public final class HomesteadSurveyor {

    private HomesteadSurveyor() {}

    public static final DeferredItem<SurveyorsTransitItem> SURVEYORS_TRANSIT =
        CreateEvenMoreRecipes.ITEMS.register("surveyors_transit",
            () -> new SurveyorsTransitItem(new Item.Properties().stacksTo(1)));

    public static final DeferredBlock<CaveChalkBlock> CAVE_CHALK_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.register("cave_chalk_mark",
            () -> new CaveChalkBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ).instabreak().sound(SoundType.STONE).noCollission().noOcclusion()));

    public static final DeferredItem<CaveChalkItem> CAVE_CHALK =
        CreateEvenMoreRecipes.ITEMS.register("cave_chalk",
            () -> new CaveChalkItem(new Item.Properties().durability(64)));

    public static void init() {}

    public static void tabItems(List<ItemStack> items) {
        items.add(SURVEYORS_TRANSIT.toStack());
        items.add(CAVE_CHALK.toStack());
    }
}
