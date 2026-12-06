package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.storm.ChargingRecipe;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectors;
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

/** JEI page for charging (FR16): the item on the left, an arrow over the Storm Collector, the result on the right and the charge cost below. */
@ParametersAreNonnullByDefault
public class ChargingCategory extends CreateRecipeCategory<ChargingRecipe> {

    public ChargingCategory(Info<ChargingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<ChargingRecipe> create() {
        return new CreateRecipeCategory.Builder<ChargingRecipe>(ChargingRecipe.class)
            .addTypedRecipes(StormCollectors.CHARGING)
            .catalyst(StormCollectors.STORM_COLLECTOR::get)
            .itemIcon(StormCollectors.STORM_COLLECTOR.get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "charging"), ChargingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChargingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 20)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.ingredient());
        ProcessingOutput output = recipe.getRollableResults().get(0);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 20)
            .setBackground(getRenderedSlot(output), -1, -1)
            .addItemStack(output.getStack());
    }

    @Override
    protected void draw(ChargingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 23);
        AllGuiTextures.JEI_ARROW.render(graphics, 108, 23);
        GuiGameElement.of(StormCollectors.STORM_COLLECTOR_ITEM.get())
            .scale(1.6)
            .at(66, 2)
            .render(graphics);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.charging.cost", recipe.charge()), 15, 52, 0xFF808080, false);
    }
}
