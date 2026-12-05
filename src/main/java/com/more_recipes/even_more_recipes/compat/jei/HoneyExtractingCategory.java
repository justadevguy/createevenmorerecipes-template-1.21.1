package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractingRecipe;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;

/** JEI page for honey extracting: the Full Apiary Frame, an arrow over the Honey Extractor, the honey and the items out. */
@ParametersAreNonnullByDefault
public class HoneyExtractingCategory extends CreateRecipeCategory<HoneyExtractingRecipe> {

    public HoneyExtractingCategory(Info<HoneyExtractingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<HoneyExtractingRecipe> create() {
        return new CreateRecipeCategory.Builder<HoneyExtractingRecipe>(HoneyExtractingRecipe.class)
            .addTypedRecipes(HoneyExtractors.HONEY_EXTRACTING)
            .catalyst(HoneyExtractors.EXTRACTOR.block()::get)
            .itemIcon(HoneyExtractors.EXTRACTOR.block().get())
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("honey_extracting"), HoneyExtractingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, HoneyExtractingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));

        addFluidSlot(builder, 100, 30, recipe.fluidResult());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 124 + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(HoneyExtractingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 68, 33);
        GuiGameElement.of(HoneyExtractors.EXTRACTOR.block().get().asItem())
            .scale(1.6)
            .at(44, 6)
            .render(graphics);
    }
}
