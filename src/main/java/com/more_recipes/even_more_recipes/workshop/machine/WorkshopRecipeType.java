package com.more_recipes.even_more_recipes.workshop.machine;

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
 * A Workshop recipe type and its serializer, as an {@link IRecipeTypeInfo} (what Create's ProcessingRecipe and its
 * JEI category builder ask for). Unlike {@code BulkRecipeTypes} this is a class, not an enum, so every Workshop
 * machine declares its own type in its own holder without touching a shared file:
 * <pre>{@code
 * public static final WorkshopRecipeType OIL_PRESSING = WorkshopRecipeType.create("oil_pressing", OilPressingRecipe::new);
 * }</pre>
 * The recipe id is {@code createevenmorerecipes:<name>} and recipes live in {@code recipe/<name>/}. Declare it in a
 * static field of a class that {@code Workshop.init()} loads (the registers are bound to the bus in
 * {@code Workshop.register}).
 */
public final class WorkshopRecipeType implements IRecipeTypeInfo {

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, CreateEvenMoreRecipes.MODID);

    private final ResourceLocation id;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializer;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> type;

    private WorkshopRecipeType(String name, Supplier<? extends RecipeSerializer<?>> serializerFactory) {
        id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
        serializer = SERIALIZERS.register(name, serializerFactory);
        type = TYPES.register(name, () -> RecipeType.simple(id));
    }

    /** A type whose recipes are Create's standard processing JSON ({@link StandardProcessingRecipe}). */
    public static WorkshopRecipeType create(String name, StandardProcessingRecipe.Factory<?> factory) {
        return new WorkshopRecipeType(name, () -> new StandardProcessingRecipe.Serializer<>(factory));
    }

    /** A type with its own serializer (recipes with params beyond Create's, like the Autoclave's {@code ultra}). */
    public static WorkshopRecipeType create(String name, Supplier<? extends RecipeSerializer<?>> serializerFactory) {
        return new WorkshopRecipeType(name, serializerFactory);
    }

    /** A type whose recipes only have limits: no recipe class needed, they are {@link LimitedRecipe}s. */
    public static WorkshopRecipeType create(String name, RecipeLimits limits) {
        WorkshopRecipeType[] type = new WorkshopRecipeType[1];
        StandardProcessingRecipe.Factory<LimitedRecipe> factory = params -> new LimitedRecipe(type[0], params, limits);
        type[0] = create(name, factory);
        return type[0];
    }

    /** Called once from {@code Workshop.register}. */
    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
        TYPES.register(modEventBus);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends RecipeSerializer<?>> T getSerializer() {
        return (T) serializer.get();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
        return (RecipeType<R>) type.get();
    }
}
