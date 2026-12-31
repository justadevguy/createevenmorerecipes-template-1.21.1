package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushingRecipe;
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

/** JEI page for jaw crushing: the item on the left, an arrow over the Jaw Crusher, up to four (chanced) results on the right. */
@ParametersAreNonnullByDefault
public class JawCrushingCategory extends CreateRecipeCategory<JawCrushingRecipe> {

    public JawCrushingCategory(Info<JawCrushingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<JawCrushingRecipe> create() {
        return new CreateRecipeCategory.Builder<JawCrushingRecipe>(JawCrushingRecipe.class)
            .addTypedRecipes(JawCrushers.JAW_CRUSHING)
            .catalyst(JawCrushers.CRUSHER.block()::get)
            .catalyst(JawCrushers.COMPRESSED_CRUSHER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.JAW_CRUSHER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.steelvariants.WhiteIron.JAW_CRUSHER.block()::get)
            .itemIcon(JawCrushers.CRUSHER.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "jaw_crushing"), JawCrushingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, JawCrushingRecipe recipe, IFocusGroup focuses) {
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
    protected void draw(JawCrushingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 78, 33);
        GuiGameElement.of(JawCrushers.CRUSHER.block().get().asItem())
            .scale(1.6)
            .at(52, 6)
            .render(graphics);
    }
}
