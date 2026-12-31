package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry.chiller.Chillers;
import com.more_recipes.even_more_recipes.industry.chiller.ChillingRecipe;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** JEI page for chilling: item and fluid inputs on the left, an arrow over the Cryo Chiller, the results on the right. */
@ParametersAreNonnullByDefault
public class ChillingCategory extends CreateRecipeCategory<ChillingRecipe> {

    public ChillingCategory(Info<ChillingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link ChillerJEI}. */
    public static CreateRecipeCategory<ChillingRecipe> create() {
        return new CreateRecipeCategory.Builder<ChillingRecipe>(ChillingRecipe.class)
            .addTypedRecipes(Chillers.CHILLING)
            .catalyst(Chillers.CHILLER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.COMPRESSED_CHILLER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.CRYO_CHILLER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.COLD_PLATE::get)
            .itemIcon(Chillers.CHILLER.block().get())
            .emptyBackground(178, 72)
            .build(ChillerJEI.id("chilling"), ChillingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChillingRecipe recipe, IFocusGroup focuses) {
        int x = 5;
        for (Ingredient ingredient : recipe.getIngredients()) {
            builder.addSlot(RecipeIngredientRole.INPUT, x, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(ingredient);
            x += 19;
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            addFluidSlot(builder, x, 30, fluid);
            x += 19;
        }

        int out = 120;
        for (FluidStack fluid : recipe.getFluidResults()) {
            addFluidSlot(builder, out, 30, fluid);
            out += 19;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (ProcessingOutput output : items) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, out, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
            out += 19;
        }
    }

    @Override
    protected void draw(ChillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 52, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        if (recipe.cold() != com.more_recipes.even_more_recipes.fluids.cold.ColdLevel.NONE) {
            GuiGameElement.of(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.COLD_PLATE_ITEM.get()).at(4, 52).render(graphics);
            graphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
                net.minecraft.network.chat.Component.translatable("createevenmorerecipes.recipe.chilling.cold",
                    net.minecraft.network.chat.Component.translatable("createevenmorerecipes.cold." + recipe.cold().key())),
                24, 56, 0x3A8FD6, false);
        }
        GuiGameElement.of(Chillers.CHILLER.block().get().asItem())
            .scale(1.6)
            .at(66, 6)
            .render(graphics);
    }
}
