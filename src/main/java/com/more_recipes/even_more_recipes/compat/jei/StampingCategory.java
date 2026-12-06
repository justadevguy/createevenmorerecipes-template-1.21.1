package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingRecipe;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers;
import com.simibubi.create.AllBlocks;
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
 * JEI page for {@code stamping}: the belt stack (with its count) on the left, the Stamping Press over a Depot in the
 * middle with the die slot and the number of strikes, the supply item above the input, the results on the right.
 */
@ParametersAreNonnullByDefault
public class StampingCategory extends CreateRecipeCategory<StampingRecipe> {

    public StampingCategory(Info<StampingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FabricationJEI}. */
    public static CreateRecipeCategory<StampingRecipe> create() {
        return new CreateRecipeCategory.Builder<StampingRecipe>(StampingRecipe.class)
            .addTypedRecipes(StampingPresses.STAMPING)
            .catalyst(StampingPresses.STAMPING_PRESS::get)
            .catalyst(StampingTiers.PARALLEL_STAMPING_PRESS::get)
            .catalyst(StampingTiers.ROUTED_STAMPING_PRESS::get)
            .itemIcon(StampingPresses.STAMPING_PRESS.get())
            .emptyBackground(178, 72)
            .build(FabricationJEI.id("stamping"), StampingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, StampingRecipe recipe, IFocusGroup focuses) {
        int count = recipe.inputCount();
        List<ItemStack> inputs = Arrays.stream(recipe.getIngredients().get(0).getItems())
            .map(stack -> stack.copyWithCount(count))
            .toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 46)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(inputs);

        if (recipe.supply() != null) {
            int supplyCount = recipe.supplyCount();
            builder.addSlot(RecipeIngredientRole.INPUT, 15, 14)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(Arrays.stream(recipe.supply().getItems()).map(stack -> stack.copyWithCount(supplyCount)).toList())
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                    Component.translatable("createevenmorerecipes.recipe.stamping.supply")));
        }

        builder.addSlot(RecipeIngredientRole.CATALYST, 78, 6)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(StampingPresses.diesOfFamily(recipe.die()))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                Component.translatable("createevenmorerecipes.recipe.stamping.die")));

        List<ProcessingOutput> outputs = recipe.getRollableResults();
        for (int i = 0; i < outputs.size(); i++) {
            ProcessingOutput output = outputs.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 126 + (i % 2) * 19, 40 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(StampingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 92, 49);
        GuiGameElement.of(StampingPresses.STAMPING_PRESS.get().asItem())
            .scale(1.4)
            .at(46, 2)
            .render(graphics);
        GuiGameElement.of(AllBlocks.DEPOT.get().asItem())
            .scale(1.4)
            .at(46, 38)
            .render(graphics);
        int strikes = recipe.strikes();
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable(strikes == 1 ? "createevenmorerecipes.recipe.stamping.strike"
                : "createevenmorerecipes.recipe.stamping.strikes", strikes),
            102, 11, 0x8B8B8B, false);
    }
}
