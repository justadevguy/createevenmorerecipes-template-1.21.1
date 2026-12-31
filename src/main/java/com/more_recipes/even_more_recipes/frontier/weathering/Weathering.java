package com.more_recipes.even_more_recipes.frontier.weathering;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.FanProcessingKit;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Bulk Weathering: an Encased Fan processing type whose catalyst is an oxidized copper grate (any age, waxed or not).
 * Holds the recipe type, its serializer and the fan type itself.
 */
public final class Weathering {
    private static final FanProcessingKit<WeatheringRecipe, WeatheringType> KIT = new FanProcessingKit<>("weathering", WeatheringRecipe::new, WeatheringType::new);

    public static final ResourceLocation ID = KIT.id;

    /** Blocks that turn an air current into weathering: the six copper grates (oxidized and waxed). */
    public static final TagKey<Block> CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/weathering"));

    public static final DeferredHolder<RecipeType<?>, RecipeType<WeatheringRecipe>> RECIPE_TYPE = KIT.recipeType;

    public static final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<WeatheringRecipe>> SERIALIZER = KIT.serializer;

    public static final DeferredHolder<FanProcessingType, WeatheringType> FAN_TYPE = KIT.fanType;

    /** What Create's processing recipes use to find their own type and serializer. */
    public static final IRecipeTypeInfo TYPE_INFO = KIT.typeInfo;

    private Weathering() {}

    public static void register(IEventBus modEventBus) {
        KIT.register(modEventBus);
    }
}
