package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen;
import com.more_recipes.even_more_recipes.homestead.kitchen.KettleCookingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

@ParametersAreNonnullByDefault
public class KettleCookingCategory extends CreateRecipeCategory<KettleCookingRecipe> {

    public KettleCookingCategory(Info<KettleCookingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<KettleCookingRecipe> create() {
        return new CreateRecipeCategory.Builder<KettleCookingRecipe>(KettleCookingRecipe.class)
            .addTypedRecipes(HomesteadKitchen.KETTLE_COOKING)
            .catalyst(HomesteadKitchen.TRIPOD_KETTLE::get)
            .itemIcon(HomesteadKitchen.TRIPOD_KETTLE.get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "kettle_cooking"), KettleCookingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, KettleCookingRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 12 + (i % 2) * 19, 14 + (i / 2) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.getIngredients().get(i));
        }
        if (!recipe.getFluidIngredients().isEmpty()) {
            addFluidSlot(builder, 52, 24, recipe.getFluidIngredients().get(0));
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 130 + i * 19, 26)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(KettleCookingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 30);
        GuiGameElement.of(HomesteadKitchen.TRIPOD_KETTLE.get().defaultBlockState())
            .scale(20)
            .at(92, 16)
            .render(graphics);
    }
}
