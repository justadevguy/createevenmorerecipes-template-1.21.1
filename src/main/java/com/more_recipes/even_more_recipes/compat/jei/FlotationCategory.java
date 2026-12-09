package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationRecipe;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for flotation: the item ingredients (identical entries merged into one counted slot) and the input fluid
 * on the left, an arrow under the Flotation Cell, then up to 4 items (2x2) and up to 2 fluids on the right, with a
 * note that the cell needs the air of an Encased Fan.
 */
@ParametersAreNonnullByDefault
public class FlotationCategory extends CreateRecipeCategory<FlotationRecipe> {

    public FlotationCategory(Info<FlotationRecipe> info) {
        super(info);
    }

    /** The ingredient entries with repeated ones merged into a count, in recipe order. */
    public static Map<Ingredient, Integer> merged(List<Ingredient> ingredients) {
        Map<String, Ingredient> byKey = new LinkedHashMap<>();
        Map<Ingredient, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            String key = Arrays.stream(ingredient.getItems())
                .map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()) + s.getComponentsPatch().toString())
                .sorted()
                .collect(Collectors.joining(","));
            Ingredient first = byKey.computeIfAbsent(key, k -> ingredient);
            counts.merge(first, 1, Integer::sum);
        }
        return counts;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, FlotationRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 19, 8 + (i / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        addFluidSlot(builder, 66, 27, recipe.input());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 2) * 19, 17 + (o / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int f = 0; f < fluids.size(); f++)
            addFluidSlot(builder, 160, 17 + f * 19, fluids.get(f));
    }

    @Override
    protected void draw(FlotationRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        GuiGameElement.of(FlotationCells.FLOTATION_CELL_ITEM.get())
            .scale(1.5)
            .at(91, 4)
            .render(graphics);
        GuiGameElement.of(AllBlocks.ENCASED_FAN.get())
            .scale(0.9)
            .at(4, 54)
            .render(graphics);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.flotation.air"), 22, 59, 0xFF808080, false);
    }
}
