package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting;
import com.more_recipes.even_more_recipes.homestead.prospecting.SluicingRecipe;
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
public class SluicingCategory extends CreateRecipeCategory<SluicingRecipe> {

    public SluicingCategory(Info<SluicingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<SluicingRecipe> create() {
        return new CreateRecipeCategory.Builder<SluicingRecipe>(SluicingRecipe.class)
            .addTypedRecipes(HomesteadProspecting.SLUICING)
            .catalyst(HomesteadProspecting.SLUICE_BOX.block()::get)
            .catalyst(HomesteadProspecting.COMPRESSED_SLUICE_BOX.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SLUICE_BOX.block()::get)
            .itemIcon(HomesteadProspecting.SLUICE_BOX.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "sluicing"), SluicingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SluicingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 16)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));
        if (!recipe.getFluidIngredients().isEmpty()) {
            addFluidSlot(builder, 15, 38, recipe.getFluidIngredients().get(0));
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            int col = i % 3;
            int row = i / 3;
            builder.addSlot(RecipeIngredientRole.OUTPUT, 112 + col * 19, 10 + row * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack())
                .addRichTooltipCallback(addStochasticTooltip(results.get(i)));
        }
    }

    @Override
    protected void draw(SluicingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 58, 30);
        GuiGameElement.of(HomesteadProspecting.SLUICE_BOX.block().get().defaultBlockState())
            .scale(20)
            .at(72, 16)
            .render(graphics);
    }
}
