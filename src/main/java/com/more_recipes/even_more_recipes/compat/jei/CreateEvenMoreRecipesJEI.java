package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.bulk_processing.FluxingRecipe;
import com.more_recipes.even_more_recipes.bulk_processing.MeltingRecipe;
import com.more_recipes.even_more_recipes.extreme_burner.client.UltraBurnerPartials;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.compat.jei.DoubleItemIcon;
import com.simibubi.create.compat.jei.EmptyBackground;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ItemLike;

/** Our JEI pages (Bulk Melting, Bulk Fluxing), and our machines listed on Create's pages for recipes they also handle. */
@JeiPlugin
public class CreateEvenMoreRecipesJEI implements IModPlugin {

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jei_plugin");

    private List<CreateRecipeCategory<?>> categories = List.of();

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        Supplier<ItemStack> extremeBurner = () -> new ItemStack(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER_ITEM.get());

        categories = List.of(
            new FanBurnerCategory<>(
                info("fan_melting", BulkRecipeTypes.MELTING, MeltingRecipe.class,
                    () -> AllBlocks.BLAZE_BURNER.asStack(),
                    List.of(namedFan("fan_melting"), () -> AllBlocks.BLAZE_BURNER.asStack(), extremeBurner)),
                () -> AllBlocks.BLAZE_BURNER.getDefaultState(),
                AllPartialModels.BLAZE_SUPER,
                AllPartialModels.BLAZE_BURNER_SUPER_RODS_2),
            new FanBurnerCategory<>(
                info("fan_fluxing", BulkRecipeTypes.FLUXING, FluxingRecipe.class,
                    extremeBurner,
                    List.of(namedFan("fan_fluxing"), extremeBurner)),
                () -> CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().defaultBlockState(),
                UltraBurnerPartials.BLAZE,
                UltraBurnerPartials.RODS_LARGE));

        registration.addRecipeCategories(categories.toArray(CreateRecipeCategory[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        categories.forEach(category -> category.registerRecipes(registration));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        categories.forEach(category -> category.registerCatalysts(registration));

        addCatalyst(registration, "spout_filling", CreateEvenMoreRecipes.COMPRESSED_SPOUT.get());
        addCatalyst(registration, "draining", CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN.get());
    }

    /** Create's JEI categories are named create:<name>; skipped if Create ever renames one. */
    private static void addCatalyst(IRecipeCatalystRegistration registration, String createCategory, ItemLike catalyst) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", createCategory))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }

    /** Page settings in the same shape Create's own fan pages use (178x72, propeller + catalyst icon). */
    private static <T extends StandardProcessingRecipe<SingleRecipeInput>> CreateRecipeCategory.Info<T> info(
        String name, BulkRecipeTypes recipeType, Class<T> recipeClass, Supplier<ItemStack> iconItem,
        List<Supplier<? extends ItemStack>> catalysts) {
        RecipeType<RecipeHolder<T>> jeiType =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
        Supplier<List<RecipeHolder<T>>> recipes = () -> Minecraft.getInstance().level.getRecipeManager()
            .getAllRecipesFor(recipeType.<SingleRecipeInput, T>getType());
        return new CreateRecipeCategory.Info<>(jeiType,
            Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe." + name),
            new EmptyBackground(178, 72),
            new DoubleItemIcon(() -> AllItems.PROPELLER.asStack(), iconItem),
            recipes,
            catalysts);
    }

    /** An Encased Fan renamed to say what goes in front of it, like Create's "Fan behind Lava". */
    private static Supplier<ItemStack> namedFan(String name) {
        ItemStack fan = AllBlocks.ENCASED_FAN.asStack();
        fan.set(DataComponents.CUSTOM_NAME, Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe." + name + ".fan")
            .withStyle(style -> style.withItalic(false)));
        return () -> fan;
    }
}
