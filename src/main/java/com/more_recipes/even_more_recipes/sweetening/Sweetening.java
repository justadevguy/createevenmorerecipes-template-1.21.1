package com.more_recipes.even_more_recipes.sweetening;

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
 * Bulk Sweetening: an Encased Fan processing type whose catalyst is a sugar cane plant.
 * Holds the recipe type, its serializer and the fan type itself.
 */
public final class Sweetening {
    private static final FanProcessingKit<SweeteningRecipe, SweeteningType> KIT = new FanProcessingKit<>("sweetening", SweeteningRecipe::new, SweeteningType::new);

    public static final ResourceLocation ID = KIT.id;

    /** Blocks that turn an air current into sweetening. Only sugar cane by default. */
    public static final TagKey<Block> CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/sweetening"));

    public static final DeferredHolder<RecipeType<?>, RecipeType<SweeteningRecipe>> RECIPE_TYPE = KIT.recipeType;

    public static final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<SweeteningRecipe>> SERIALIZER = KIT.serializer;

    public static final DeferredHolder<FanProcessingType, SweeteningType> FAN_TYPE = KIT.fanType;

    /** What Create's processing recipes use to find their own type and serializer. */
    public static final IRecipeTypeInfo TYPE_INFO = KIT.typeInfo;

    private Sweetening() {}

    public static void register(IEventBus modEventBus) {
        KIT.register(modEventBus);
    }
}
