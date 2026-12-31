package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids2.juicing.Juicing;
import com.more_recipes.even_more_recipes.fluids2.juicing.JuicingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** JEI page for juicing: the item on the left, an arrow over the Juice Press, the juice and any byproduct on the right. */
@ParametersAreNonnullByDefault
public class JuicingCategory extends CreateRecipeCategory<JuicingRecipe> {

    public JuicingCategory(Info<JuicingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link BreweryJEI}. */
    public static CreateRecipeCategory<JuicingRecipe> create() {
        return new CreateRecipeCategory.Builder<JuicingRecipe>(JuicingRecipe.class)
            .addTypedRecipes(Juicing.JUICING)
            .catalyst(Juicing.PRESS.block()::get)
            .catalyst(Juicing.COMPRESSED_PRESS.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.JUICE_PRESS.block()::get)
            .itemIcon(Juicing.PRESS.block().get())
            .emptyBackground(178, 72)
            .build(BreweryJEI.id("juicing"), JuicingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, JuicingRecipe recipe, IFocusGroup focuses) {
        int count = recipe.getIngredients().size();
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack stack : recipe.getIngredients().get(0).getItems())
            inputs.add(stack.copyWithCount(count));
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(inputs);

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
    protected void draw(JuicingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 72, 33);
        GuiGameElement.of(Juicing.PRESS.block().get().asItem())
            .scale(1.6)
            .at(46, 6)
            .render(graphics);
    }
}
