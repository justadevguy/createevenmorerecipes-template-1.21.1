package com.more_recipes.even_more_recipes.freezing;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Bulk Freezing: an Encased Fan processing type whose catalyst is powder snow (or a powder snow cauldron).
 * Holds the recipe type, its serializer and the fan type itself.
 */
public final class Freezing {
    public static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "freezing");

    /** Blocks that turn an air current into freezing: powder snow and a powder snow cauldron. */
    public static final TagKey<Block> CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/freezing"));

    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    // Create's own registry of fan processing types (blasting, smoking, haunting, splashing).
    private static final DeferredRegister<FanProcessingType> FAN_PROCESSING_TYPES =
        DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FreezingRecipe>> RECIPE_TYPE =
        RECIPE_TYPES.register("freezing", () -> RecipeType.simple(ID));

    public static final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<FreezingRecipe>> SERIALIZER =
        RECIPE_SERIALIZERS.register("freezing", () -> new StandardProcessingRecipe.Serializer<>(FreezingRecipe::new));

    public static final DeferredHolder<FanProcessingType, FreezingType> FAN_TYPE =
        FAN_PROCESSING_TYPES.register("freezing", FreezingType::new);

    /** What Create's processing recipes use to find their own type and serializer. */
    public static final IRecipeTypeInfo TYPE_INFO = new IRecipeTypeInfo() {
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends RecipeSerializer<?>> T getSerializer() {
            return (T) SERIALIZER.get();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
            return (RecipeType<R>) RECIPE_TYPE.get();
        }
    };

    private Freezing() {}

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        FAN_PROCESSING_TYPES.register(modEventBus);
    }
}
