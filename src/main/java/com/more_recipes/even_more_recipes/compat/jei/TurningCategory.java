package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.frontier.lathe.Lathes;
import com.more_recipes.even_more_recipes.frontier.lathe.TurningRecipe;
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

/** JEI page for turning: the wood on the left, an arrow over the Brass Lathe, up to two (chanced) results on the right. */
@ParametersAreNonnullByDefault
public class TurningCategory extends CreateRecipeCategory<TurningRecipe> {

    public TurningCategory(Info<TurningRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<TurningRecipe> create() {
        return new CreateRecipeCategory.Builder<TurningRecipe>(TurningRecipe.class)
            .addTypedRecipes(Lathes.TURNING)
            .catalyst(Lathes.LATHE.block()::get)
            .itemIcon(Lathes.LATHE.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "turning"), TurningCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, TurningRecipe recipe, IFocusGroup focuses) {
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
    protected void draw(TurningRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 78, 33);
        GuiGameElement.of(Lathes.LATHE.block().get().asItem())
            .scale(1.6)
            .at(52, 6)
            .render(graphics);
    }
}
