package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen;
import com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadSmokingRecipe;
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
public class HomesteadSmokingCategory extends CreateRecipeCategory<HomesteadSmokingRecipe> {

    public HomesteadSmokingCategory(Info<HomesteadSmokingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<HomesteadSmokingRecipe> create() {
        return new CreateRecipeCategory.Builder<HomesteadSmokingRecipe>(HomesteadSmokingRecipe.class)
            .addTypedRecipes(HomesteadKitchen.HOMESTEAD_SMOKING)
            .catalyst(HomesteadKitchen.SMOKEHOUSE.block()::get)
            .catalyst(HomesteadKitchen.COMPRESSED_SMOKEHOUSE.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SMOKEHOUSE.block()::get)
            .itemIcon(HomesteadKitchen.SMOKEHOUSE.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "homestead_smoking"), HomesteadSmokingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, HomesteadSmokingRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 15 + i * 19, 26)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.getIngredients().get(i));
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 126 + (i % 2) * 19, 18 + (i / 2) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(HomesteadSmokingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 68, 30);
        GuiGameElement.of(HomesteadKitchen.SMOKEHOUSE.block().get().defaultBlockState())
            .scale(20)
            .at(84, 16)
            .render(graphics);
    }
}
