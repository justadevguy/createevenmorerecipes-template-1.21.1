package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry.salvager.SalvagingRecipe;
import com.more_recipes.even_more_recipes.industry.salvager.Salvagers;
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

/**
 * JEI page for salvaging: the equipment on the left, an arrow over the Salvager, the full-durability return in a grid on
 * the right, and a line saying the return shrinks with the item's wear.
 */
@ParametersAreNonnullByDefault
public class SalvagingCategory extends CreateRecipeCategory<SalvagingRecipe> {

    private static final int COLUMNS = 5;

    public SalvagingCategory(Info<SalvagingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link SalvagerJEI}. */
    public static CreateRecipeCategory<SalvagingRecipe> create() {
        return new CreateRecipeCategory.Builder<SalvagingRecipe>(SalvagingRecipe.class)
            .addTypedRecipes(Salvagers.SALVAGING)
            .catalyst(Salvagers.SALVAGER.block()::get)
            .catalyst(Salvagers.COMPRESSED_SALVAGER.block()::get)
            .itemIcon(Salvagers.SALVAGER.block().get())
            .emptyBackground(190, 82)
            .build(SalvagerJEI.id("salvaging"), SalvagingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SalvagingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 26)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                Component.translatable("createevenmorerecipes.salvager.jei_durability")));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 88 + (i % COLUMNS) * 19, 8 + (i / COLUMNS) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(SalvagingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 56, 29);
        GuiGameElement.of(Salvagers.SALVAGER.block().get().asItem())
            .scale(1.6)
            .at(28, 22)
            .render(graphics);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.salvager.jei_durability"), 6, 62, 0x808080, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.salvager.jei_enchantments"), 6, 72, 0x808080, false);
    }
}
