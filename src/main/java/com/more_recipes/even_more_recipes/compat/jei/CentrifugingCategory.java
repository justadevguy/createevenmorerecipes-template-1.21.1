package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for centrifuging: the input fluid on the left, an arrow over the Centrifuge, then up to 4 items (2x2)
 * and up to 2 fluids on the right.
 */
@ParametersAreNonnullByDefault
public class CentrifugingCategory extends CreateRecipeCategory<CentrifugingRecipe> {

    public CentrifugingCategory(Info<CentrifugingRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CentrifugingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 15, 30, recipe.input());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 104 + (i % 2) * 19, 21 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int i = 0; i < fluids.size(); i++)
            addFluidSlot(builder, 148, 21 + i * 19, fluids.get(i));
    }

    @Override
    protected void draw(CentrifugingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 44, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 72, 33);
        GuiGameElement.of(Centrifuges.CENTRIFUGE_ITEM.get())
            .scale(1.6)
            .at(46, 6)
            .render(graphics);
        graphics.drawCenteredString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.centrifuging.rpm", CentrifugeBlockEntity.MIN_RPM),
            89, 58, 0xFF808080);
    }
}
