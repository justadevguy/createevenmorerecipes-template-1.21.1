package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.bath.BathTiers;
import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBaths;
import com.more_recipes.even_more_recipes.redstone.recipe.StabilizingRecipe;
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
import net.minecraft.resources.ResourceLocation;

/** JEI page for stabilizing (Redstone R5): the part and both bath fluids on the left, the bath in the middle, the part and the Spent fluid on the right. */
@ParametersAreNonnullByDefault
public class StabilizingCategory extends CreateRecipeCategory<StabilizingRecipe> {

    public StabilizingCategory(Info<StabilizingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<StabilizingRecipe> create() {
        return new CreateRecipeCategory.Builder<StabilizingRecipe>(StabilizingRecipe.class)
            .addTypedRecipes(RedstoneSynthesis.STABILIZING)
            .catalyst(StabilizingBaths.BATH::get)
            .catalyst(BathTiers.COMPRESSED_BATH::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.STABILIZING_BATH.block()::get)
            .catalyst(BathTiers.PARALLEL.master()::get)
            .catalyst(BathTiers.ROUTED.master()::get)
            .itemIcon(StabilizingBaths.BATH.get())
            .emptyBackground(178, 80)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "stabilizing"), StabilizingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, StabilizingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 14, 8)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));
        for (int i = 0; i < recipe.getFluidIngredients().size(); i++)
            addFluidSlot(builder, 14 + 20 * (i + 1), 8, recipe.getFluidIngredients().get(i));
        ProcessingOutput output = recipe.getRollableResults().get(0);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 8)
            .setBackground(getRenderedSlot(output), -1, -1)
            .addItemStack(output.getStack());
        if (!recipe.getFluidResults().isEmpty())
            addFluidSlot(builder, 141, 30, recipe.getFluidResults().get(0));
    }

    @Override
    protected void draw(StabilizingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 40, 30);
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 12);
        GuiGameElement.of(StabilizingBaths.BATH_ITEM.get())
            .scale(1.8)
            .at(60, 40)
            .render(graphics);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.stabilizing.time", recipe.time() / 20f),
            14, 66, 0xFF808080, false);
    }
}
