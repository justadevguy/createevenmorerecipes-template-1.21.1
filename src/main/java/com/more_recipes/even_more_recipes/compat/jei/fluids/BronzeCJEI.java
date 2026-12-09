package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.bottler.Bottlers;
import com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils;
import com.more_recipes.even_more_recipes.fluids.hose.Hoses;
import com.more_recipes.even_more_recipes.fluids.leacher.LeachingRecipe;
import com.more_recipes.even_more_recipes.fluids.leacher.Leachers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI of Fluid Expansion stage F3c (Hose Reel, Bottling Machine, Lye Leacher, Condensing Coil): the Leaching category,
 * the Bottling Machine as a catalyst of Create's filling page and info pages. Hooked from {@code FluidExpansionJEI}.
 */
public final class BronzeCJEI {

    private BronzeCJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(LeachingCategory.create());
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Hoses.HOSE.toStack(), "hose");
        info(registration, Hoses.REEL_ITEM.toStack(), "hose_reel");
        info(registration, Bottlers.BOTTLER.stack(), "bottling_machine");
        info(registration, CondensingCoils.COIL_ITEM.toStack(), "condensing_coil");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath("create", "spout_filling"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, Bottlers.BOTTLER.block().get()));
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids." + id));
    }

    /** Leaching: an item and a fluid over the Lye Leacher, a fluid out. */
    @ParametersAreNonnullByDefault
    public static class LeachingCategory extends CreateRecipeCategory<LeachingRecipe> {

        public LeachingCategory(Info<LeachingRecipe> info) {
            super(info);
        }

        public static CreateRecipeCategory<LeachingRecipe> create() {
            return new CreateRecipeCategory.Builder<LeachingRecipe>(LeachingRecipe.class)
                .addTypedRecipes(Leachers.LEACHING)
                .catalyst(Leachers.LEACHER::get)
                .itemIcon(Leachers.LEACHER.get())
                .emptyBackground(178, 72)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "leaching"), LeachingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, LeachingRecipe recipe, IFocusGroup focuses) {
            int x = 5;
            for (Ingredient ingredient : recipe.getIngredients()) {
                builder.addSlot(RecipeIngredientRole.INPUT, x, 30)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addIngredients(ingredient);
                x += 19;
            }
            for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
                addFluidSlot(builder, x, 30, fluid);
                x += 19;
            }
            int out = 120;
            for (FluidStack fluid : recipe.getFluidResults()) {
                addFluidSlot(builder, out, 30, fluid);
                out += 19;
            }
        }

        @Override
        protected void draw(LeachingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 52, 33);
            AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
            GuiGameElement.of(Leachers.LEACHER_ITEM.get())
                .scale(1.6)
                .at(66, 6)
                .render(graphics);
        }
    }
}
