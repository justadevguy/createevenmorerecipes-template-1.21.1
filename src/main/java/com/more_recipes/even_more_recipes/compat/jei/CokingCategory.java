package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokingRecipe;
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

/** JEI page for coking: the item on the left, an arrow over the Coke Oven, the fluids (Creosote, Coke Oven Gas) and the items on the right. */
@ParametersAreNonnullByDefault
public class CokingCategory extends CreateRecipeCategory<CokingRecipe> {

    public CokingCategory(Info<CokingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<CokingRecipe> create() {
        return new CreateRecipeCategory.Builder<CokingRecipe>(CokingRecipe.class)
            .addTypedRecipes(CokeOvens.COKING)
            .catalyst(CokeOvens.CONTROLLER.block()::get)
            .catalyst(CokeOvens.COMPRESSED_CONTROLLER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4.COKE_OVEN_CONTROLLER.block()::get)
            .itemIcon(CokeOvens.CONTROLLER.block().get())
            .emptyBackground(200, 78)
            .build(WorkshopJEI.id("coking"), CokingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CokingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));

        int x = 110;
        for (FluidStack fluid : recipe.fluidOutputs()) {
            if (fluid.isEmpty())
                continue;
            addFluidSlot(builder, x, 30, fluid);
            x += 24;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, x + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(CokingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 78, 33);
        GuiGameElement.of(CokeOvens.CONTROLLER.block().get().asItem())
            .scale(1.6)
            .at(52, 6)
            .render(graphics);
        int seconds = Math.max(1, recipe.getProcessingDuration() / 20);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.coking.time", seconds),
            15, 62, 0x808080, false);
    }
}
