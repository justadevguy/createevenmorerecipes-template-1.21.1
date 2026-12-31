package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.amalgamator.Amalgamators;
import com.more_recipes.even_more_recipes.redstone.recipe.AmalgamatingRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for amalgamating (R3): up to four items and the fluid on the left, an arrow under the Amalgamator, the
 * results on the right and the time at 32 RPM below.
 */
@ParametersAreNonnullByDefault
public class AmalgamatingCategory extends CreateRecipeCategory<AmalgamatingRecipe> {

    public AmalgamatingCategory(Info<AmalgamatingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<AmalgamatingRecipe> create() {
        return new CreateRecipeCategory.Builder<AmalgamatingRecipe>(AmalgamatingRecipe.class)
            .addTypedRecipes(RedstoneSynthesis.AMALGAMATING)
            .catalyst(Amalgamators.AMALGAMATOR.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.COMPRESSED_AMALGAMATOR.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.AMALGAMATOR.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.PARALLEL_AMALGAMATOR.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.redstone.amalgamator.AmalgamatorTiers.ROUTED_AMALGAMATOR.block()::get)
            .itemIcon(Amalgamators.AMALGAMATOR.block().get())
            .emptyBackground(178, 78)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "amalgamating"), AmalgamatingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, AmalgamatingRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> items = recipe.getIngredients();
        for (int i = 0; i < items.size(); i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + (i % 2) * 19, 7 + (i / 2) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(items.get(i));
        addFluidSlot(builder, 14, 48, recipe.fluidInput());
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++)
            builder.addSlot(RecipeIngredientRole.OUTPUT, 131 + i * 19, 20)
                .setBackground(getRenderedSlot(results.get(i)), -1, -1)
                .addItemStack(results.get(i).getStack());
    }

    @Override
    protected void draw(AmalgamatingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 45, 20);
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 20);
        GuiGameElement.of(Amalgamators.AMALGAMATOR.item().get())
            .scale(1.6)
            .at(60, 4)
            .render(graphics);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.amalgamating.time", recipe.time() / 20f),
            60, 56, 0xFF808080, false);
    }
}
