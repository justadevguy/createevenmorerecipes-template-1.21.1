package com.more_recipes.even_more_recipes.growing;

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
 * Bulk Growing: an Encased Fan processing type whose catalyst is a sapling (or a potted one).
 * Holds the recipe type, its serializer and the fan type itself.
 */
public final class Growing {
    private static final FanProcessingKit<GrowingRecipe, GrowingType> KIT = new FanProcessingKit<>("growing", GrowingRecipe::new, GrowingType::new);

    public static final ResourceLocation ID = KIT.id;

    /** Blocks that turn an air current into growing: saplings and potted saplings. */
    public static final TagKey<Block> CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/growing"));

    public static final DeferredHolder<RecipeType<?>, RecipeType<GrowingRecipe>> RECIPE_TYPE = KIT.recipeType;

    public static final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<GrowingRecipe>> SERIALIZER = KIT.serializer;

    public static final DeferredHolder<FanProcessingType, GrowingType> FAN_TYPE = KIT.fanType;

    /** What Create's processing recipes use to find their own type and serializer. */
    public static final IRecipeTypeInfo TYPE_INFO = KIT.typeInfo;

    private Growing() {}

    /**
     * Growing's share of the Fan Extension boost. Growing takes half of it: the boost 1, 2, 4, 6 gives 1,
     * 1.5, 2, 3 (anything else: {@code max(1, fanBoost / 2)}). Items process this many steps per tick
     * (the fraction is a chance of one more step), and {@link #growthMultiplier} doubles it for plants and babies.
     */
    public static float boost(int fanBoost) {
        return switch (fanBoost) {
            case 1 -> 1f;
            case 2 -> 1.5f;
            case 4 -> 2f;
            case 6 -> 3f;
            default -> Math.max(1, fanBoost / 2f);
        };
    }

    /** How many times as fast plants and baby animals grow in a Growing current: 2, 3, 4 or 6. */
    public static int growthMultiplier(int fanBoost) {
        return Math.round(2 * boost(fanBoost));
    }

    /**
     * One Fan Extension tier higher: the next boost on the ladder 1, 2, 4, 6 (a boost above the ladder, as the Thermal
     * Fan Extension's, moves up to the next rung or stays put once past 6). Composted Soil under a plant grants it.
     */
    public static int nextBoost(int fanBoost) {
        for (int rung : new int[] {1, 2, 4, 6})
            if (rung > fanBoost)
                return rung;
        return fanBoost;
    }

    public static void register(IEventBus modEventBus) {
        KIT.register(modEventBus);
    }
}
