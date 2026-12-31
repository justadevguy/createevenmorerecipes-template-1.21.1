package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPressingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;

/** JEI page for oil pressing: the item on the left, an arrow over the Seed Oil Press, the oil and any byproducts on the right. */
@ParametersAreNonnullByDefault
public class OilPressingCategory extends CreateRecipeCategory<OilPressingRecipe> {

    public OilPressingCategory(Info<OilPressingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<OilPressingRecipe> create() {
        return new CreateRecipeCategory.Builder<OilPressingRecipe>(OilPressingRecipe.class)
            .addTypedRecipes(OilPresses.OIL_PRESSING)
            .catalyst(OilPresses.PRESS.block()::get)
            .catalyst(OilPresses.COMPRESSED_PRESS.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SEED_OIL_PRESS.block()::get)
            .itemIcon(OilPresses.PRESS.block().get())
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("oil_pressing"), OilPressingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, OilPressingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));

        addFluidSlot(builder, 110, 30, recipe.fluidResult());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 134 + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(OilPressingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 72, 33);
        GuiGameElement.of(OilPresses.PRESS.block().get().asItem())
            .scale(1.6)
            .at(46, 6)
            .render(graphics);
    }
}
