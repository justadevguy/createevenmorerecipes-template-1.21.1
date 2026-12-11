package com.more_recipes.even_more_recipes.utility_alloys;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
 * Recipe types for Utility Alloys machines ({@code alloying} and {@code tempering}).
 */
public final class AlloyRecipeType implements IRecipeTypeInfo {

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, CreateEvenMoreRecipes.MODID);

    private final ResourceLocation id;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializer;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> type;

    private AlloyRecipeType(String name, Supplier<? extends RecipeSerializer<?>> serializerFactory) {
        id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
        serializer = SERIALIZERS.register(name, serializerFactory);
        type = TYPES.register(name, () -> RecipeType.simple(id));
    }

    public static AlloyRecipeType create(String name, StandardProcessingRecipe.Factory<?> factory) {
        return new AlloyRecipeType(name, () -> new StandardProcessingRecipe.Serializer<>(factory));
    }

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
        TYPES.register(modEventBus);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends RecipeSerializer<?>> T getSerializer() {
        return (T) serializer.get();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
        return (RecipeType<R>) type.get();
    }
}
