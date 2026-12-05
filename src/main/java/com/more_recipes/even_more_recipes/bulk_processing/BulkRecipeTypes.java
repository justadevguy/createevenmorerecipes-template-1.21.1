package com.more_recipes.even_more_recipes.bulk_processing;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveRecipe;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugingRecipe;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Our Create processing recipe types. Create's ProcessingRecipe asks an {@link IRecipeTypeInfo} for its type and
 * serializer, so this mirrors Create's own AllRecipeTypes (which is Registrate-free, plain DeferredRegister).
 */
public enum BulkRecipeTypes implements IRecipeTypeInfo {

    MELTING(MeltingRecipe::new),
    FLUXING(FluxingRecipe::new),
    CENTRIFUGING(CentrifugingRecipe::new),
    FLOTATION(FlotationRecipe::new),
    AUTOCLAVING(AutoclaveRecipe.Serializer::new);

    private final ResourceLocation id;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializer;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> type;

    /** A type whose recipes are Create's standard processing recipes. */
    BulkRecipeTypes(StandardProcessingRecipe.Factory<?> factory) {
        this(() -> new StandardProcessingRecipe.Serializer<>(factory));
    }

    /** A type with its own serializer (recipes with params beyond Create's, like the Autoclave's {@code ultra}). */
    BulkRecipeTypes(Supplier<? extends RecipeSerializer<?>> serializerFactory) {
        String name = name().toLowerCase(Locale.ROOT);
        id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
        serializer = Registers.SERIALIZERS.register(name, serializerFactory);
        type = Registers.TYPES.register(name, () -> RecipeType.simple(id));
    }

    public static void register(IEventBus modEventBus) {
        Registers.SERIALIZERS.register(modEventBus);
        Registers.TYPES.register(modEventBus);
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

    /** The recipe of this type that takes the given item, if any. */
    public <R extends Recipe<SingleRecipeInput>> Optional<RecipeHolder<R>> find(ItemStack stack, Level level) {
        return level.getRecipeManager().getRecipeFor(this.<SingleRecipeInput, R>getType(), new SingleRecipeInput(stack), level);
    }

    /** Enum constants can't touch the enum's own static fields from their constructors, hence the holder. */
    private static class Registers {
        private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
        private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, CreateEvenMoreRecipes.MODID);
    }
}
