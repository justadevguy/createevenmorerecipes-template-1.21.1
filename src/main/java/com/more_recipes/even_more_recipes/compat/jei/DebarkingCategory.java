package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.frontier.tanning.DebarkingRecipe;
import com.more_recipes.even_more_recipes.frontier.tanning.Tanning;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;

/** JEI page for debarking: one log, an arrow over the Debarker, up to three results. */
@ParametersAreNonnullByDefault
public class DebarkingCategory extends CreateRecipeCategory<DebarkingRecipe> {

    public DebarkingCategory(Info<DebarkingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link TanningJEI}. */
    public static CreateRecipeCategory<DebarkingRecipe> create() {
        return new CreateRecipeCategory.Builder<DebarkingRecipe>(DebarkingRecipe.class)
            .addTypedRecipes(Tanning.DEBARKING)
            .catalyst(Tanning.DEBARKER.block()::get)
            .itemIcon(Tanning.DEBARKER.block().get())
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("debarking"), DebarkingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, DebarkingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 110 + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(DebarkingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 33);
        GuiGameElement.of(Tanning.DEBARKER.block().get().asItem())
            .scale(1.6)
            .at(50, 10)
            .render(graphics);
    }
}
