package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.millworks.mills.MillMachines;
import com.more_recipes.even_more_recipes.millworks.mills.PugMillingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** JEI page for pug milling: up to two items and a fluid on the left, an arrow over the Pug Mill, up to two results. */
@ParametersAreNonnullByDefault
public class PugMillingCategory extends CreateRecipeCategory<PugMillingRecipe> {

    public PugMillingCategory(Info<PugMillingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link MillworksMillsJEI}. */
    public static CreateRecipeCategory<PugMillingRecipe> create() {
        return new CreateRecipeCategory.Builder<PugMillingRecipe>(PugMillingRecipe.class)
            .addTypedRecipes(MillMachines.PUG_MILLING)
            .catalyst(MillMachines.PUG_MILL.block()::get)
            .itemIcon(MillMachines.PUG_MILL.block().get())
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("pug_milling"), PugMillingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, PugMillingRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> items = recipe.getIngredients();
        for (int i = 0; i < items.size(); i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(items.get(i));
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients())
            addFluidSlot(builder, 5 + 2 * 19, 30, fluid);

        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            ProcessingOutput output = results.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 134 + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(PugMillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 33);
        GuiGameElement.of(MillMachines.PUG_MILL.block().get().asItem())
            .scale(1.6)
            .at(72, 6)
            .render(graphics);
    }
}
