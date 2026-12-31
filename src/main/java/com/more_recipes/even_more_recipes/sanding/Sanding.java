package com.more_recipes.even_more_recipes.sanding;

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
 * Bulk Sanding: an Encased Fan processing type whose catalyst is a dead bush.
 * Holds the recipe type, its serializer and the fan type itself.
 */
public final class Sanding {
    private static final FanProcessingKit<SandingRecipe, SandingType> KIT = new FanProcessingKit<>("sanding", SandingRecipe::new, SandingType::new);

    public static final ResourceLocation ID = KIT.id;

    /** Blocks that turn an air current into sanding: a dead bush, potted or not. */
    public static final TagKey<Block> CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/sanding"));

    public static final DeferredHolder<RecipeType<?>, RecipeType<SandingRecipe>> RECIPE_TYPE = KIT.recipeType;

    public static final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<SandingRecipe>> SERIALIZER = KIT.serializer;

    public static final DeferredHolder<FanProcessingType, SandingType> FAN_TYPE = KIT.fanType;

    /** What Create's processing recipes use to find their own type and serializer. */
    public static final IRecipeTypeInfo TYPE_INFO = KIT.typeInfo;

    private Sanding() {}

    private static boolean gemSanded;

    /** SandingType.process calls this when it polished a rough gem with a Create sandpaper recipe. */
    public static void markGemSanded() {
        gemSanded = true;
    }

    /** True once after a gem was sanded; used right after the fan processing step (server thread only). */
    public static boolean consumeGemSanded() {
        boolean was = gemSanded;
        gemSanded = false;
        return was;
    }

    public static void register(IEventBus modEventBus) {
        KIT.register(modEventBus);
    }
}
