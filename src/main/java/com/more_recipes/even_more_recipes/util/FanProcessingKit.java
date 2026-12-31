package com.more_recipes.even_more_recipes.util;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Everything an Encased Fan processing type registers the same way (Drying, Freezing, Weathering, Growing, Sanding,
 * Sweetening): the recipe type, its Create-style serializer, the fan processing type and the {@link IRecipeTypeInfo}
 * Create's processing recipes use to find their own type. A type's class creates one kit and exposes the fields under
 * its own constant names; only its catalyst tag and extras stay in the class.
 */
public final class FanProcessingKit<R extends StandardProcessingRecipe<?>, T extends FanProcessingType> {

    public final ResourceLocation id;
    public final DeferredHolder<RecipeType<?>, RecipeType<R>> recipeType;
    public final DeferredHolder<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<R>> serializer;
    public final DeferredHolder<FanProcessingType, T> fanType;
    public final IRecipeTypeInfo typeInfo;

    private final DeferredRegister<RecipeType<?>> recipeTypes =
        DeferredRegister.create(Registries.RECIPE_TYPE, CreateEvenMoreRecipes.MODID);
    private final DeferredRegister<RecipeSerializer<?>> recipeSerializers =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    // Create's own registry of fan processing types (blasting, smoking, haunting, splashing).
    private final DeferredRegister<FanProcessingType> fanProcessingTypes =
        DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, CreateEvenMoreRecipes.MODID);

    /** @param name the id path of the recipe type, serializer and fan type (e.g. {@code drying}) */
    public FanProcessingKit(String name, StandardProcessingRecipe.Factory<R> recipeFactory, Supplier<T> fanTypeFactory) {
        id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
        recipeType = recipeTypes.register(name, () -> RecipeType.simple(id));
        serializer = recipeSerializers.register(name, () -> new StandardProcessingRecipe.Serializer<>(recipeFactory));
        fanType = fanProcessingTypes.register(name, fanTypeFactory);
        typeInfo = new IRecipeTypeInfo() {
            @Override
            public ResourceLocation getId() {
                return id;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <S extends RecipeSerializer<?>> S getSerializer() {
                return (S) serializer.get();
            }

            @Override
            @SuppressWarnings("unchecked")
            public <I extends RecipeInput, X extends Recipe<I>> RecipeType<X> getType() {
                return (RecipeType<X>) recipeType.get();
            }
        };
    }

    public void register(IEventBus modEventBus) {
        recipeTypes.register(modEventBus);
        recipeSerializers.register(modEventBus);
        fanProcessingTypes.register(modEventBus);
    }
}
