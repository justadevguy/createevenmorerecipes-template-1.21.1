package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.homestead.dairy.ChurningRecipe;
import com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy;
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
public class ChurningCategory extends CreateRecipeCategory<ChurningRecipe> {

    public ChurningCategory(Info<ChurningRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<ChurningRecipe> create() {
        return new CreateRecipeCategory.Builder<ChurningRecipe>(ChurningRecipe.class)
            .addTypedRecipes(HomesteadDairy.CHURNING)
            .catalyst(HomesteadDairy.DAIRY_CHURN.block()::get)
            .catalyst(HomesteadDairy.COMPRESSED_DAIRY_CHURN.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.DAIRY_CHURN.block()::get)
            .itemIcon(HomesteadDairy.DAIRY_CHURN.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "churning"), ChurningCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChurningRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 15 + i * 19, 16)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.getIngredients().get(i));
        }
        if (!recipe.getFluidIngredients().isEmpty()) {
            addFluidSlot(builder, 15, 38, recipe.getFluidIngredients().get(0));
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 126 + (i % 2) * 19, 18 + (i / 2) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(ChurningRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 68, 30);
        GuiGameElement.of(HomesteadDairy.DAIRY_CHURN.block().get().defaultBlockState())
            .scale(20)
            .at(84, 16)
            .render(graphics);
    }
}
