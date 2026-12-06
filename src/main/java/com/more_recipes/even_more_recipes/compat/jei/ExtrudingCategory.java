package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.extruder.Extruders;
import com.more_recipes.even_more_recipes.fabrication.extruder.ExtrudingRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.HeatCondition;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for extruding: the item ingredients (with their counts) on the left, an arrow under the Extruder, the
 * result on the right, Create's heat bar with a Blaze Burner and "Requires Heated" below (every recipe needs it), and
 * a line about lubrication.
 */
@ParametersAreNonnullByDefault
public class ExtrudingCategory extends CreateRecipeCategory<ExtrudingRecipe> {

    public ExtrudingCategory(Info<ExtrudingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FabricationJEI}. */
    public static CreateRecipeCategory<ExtrudingRecipe> create() {
        return new CreateRecipeCategory.Builder<ExtrudingRecipe>(ExtrudingRecipe.class)
            .addTypedRecipes(Extruders.EXTRUDING)
            .catalyst(Extruders.EXTRUDER.block()::get)
            .itemIcon(Extruders.EXTRUDER.block().get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "extruding"), ExtrudingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ExtrudingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 14 + i * 19, 31)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 3) * 19, 31 + (o / 3) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
            .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
    }

    @Override
    protected void draw(ExtrudingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(Extruders.EXTRUDER.block().get().asItem())
            .scale(1.5)
            .at(78, 8)
            .render(graphics);
        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.recipe.extruding.heat"),
            9, 86, HeatCondition.HEATED.getColor(), false);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.recipe.extruding.lubricant"),
            9, 66, 0xE0B83A, false);
    }
}
