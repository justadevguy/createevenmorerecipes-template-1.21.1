package com.more_recipes.even_more_recipes.compat.jei.industry2;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry2.castiron.sluice.SluiceRecipe;
import com.more_recipes.even_more_recipes.industry2.castiron.sluice.Sluices;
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
import net.minecraft.world.item.crafting.Ingredient;

/** JEI page for sluicing: an item and water in, up to 2 items out (some with a chance). */
@ParametersAreNonnullByDefault
public class WashingCategory extends CreateRecipeCategory<SluiceRecipe> {

    public WashingCategory(Info<SluiceRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<SluiceRecipe> create() {
        return new CreateRecipeCategory.Builder<SluiceRecipe>(SluiceRecipe.class)
            .addTypedRecipes(Sluices.SLUICING)
            .catalyst(Sluices.SLUICE::get)
            .itemIcon(Sluices.SLUICE.get())
            .emptyBackground(150, 60)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "washing"), WashingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SluiceRecipe recipe, IFocusGroup focuses) {
        Ingredient ingredient = recipe.getIngredients().get(0);
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 20).setBackground(getRenderedSlot(), -1, -1).addIngredients(ingredient);
        addFluidSlot(builder, 28, 20, recipe.fluidInput());
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 107 + o * 19, 20)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(SluiceRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 58, 24);
        GuiGameElement.of(Sluices.SLUICE_ITEM.get()).scale(1.5).at(60, 2).render(graphics);
    }
}
