package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammeringRecipe;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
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
import net.minecraft.world.item.ItemStack;

/**
 * JEI page for {@code hammering}: the anvil stack (with its count) on the left, the Trip Hammer over a Trip Anvil in
 * the middle with the number of strikes, the results on the right.
 */
@ParametersAreNonnullByDefault
public class HammeringCategory extends CreateRecipeCategory<HammeringRecipe> {

    public HammeringCategory(Info<HammeringRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<HammeringRecipe> create() {
        return new CreateRecipeCategory.Builder<HammeringRecipe>(HammeringRecipe.class)
            .addTypedRecipes(TripHammers.HAMMERING)
            .catalyst(TripHammers.TRIP_HAMMER::get)
            .catalyst(TripHammers.TRIP_ANVIL::get)
            .catalyst(HammerTiers.COMPRESSED_TRIP_HAMMER::get)
            .catalyst(HammerTiers.PARALLEL_TRIP_HAMMER::get)
            .catalyst(HammerTiers.ROUTED_TRIP_HAMMER::get)
            .catalyst(HammerTiers.COMPRESSED_PARALLEL_TRIP_HAMMER::get)
            .itemIcon(TripHammers.TRIP_HAMMER.get())
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("hammering"), HammeringCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, HammeringRecipe recipe, IFocusGroup focuses) {
        int count = recipe.inputCount();
        List<ItemStack> inputs = Arrays.stream(recipe.getIngredients().get(0).getItems())
            .map(stack -> stack.copyWithCount(count))
            .toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 38)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(inputs);

        List<ProcessingOutput> outputs = recipe.getRollableResults();
        for (int i = 0; i < outputs.size(); i++) {
            ProcessingOutput output = outputs.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 120 + (i % 2) * 19, 30 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(HammeringRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 85, 41);
        GuiGameElement.of(TripHammers.TRIP_HAMMER.get().asItem())
            .scale(1.4)
            .at(46, 2)
            .render(graphics);
        GuiGameElement.of(TripHammers.TRIP_ANVIL.get().asItem())
            .scale(1.4)
            .at(46, 34)
            .render(graphics);
        int strikes = recipe.strikes();
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable(strikes == 1 ? "createevenmorerecipes.recipe.hammering.strike"
                : "createevenmorerecipes.recipe.hammering.strikes", strikes),
            90, 6, 0x8B8B8B, false);
    }
}
