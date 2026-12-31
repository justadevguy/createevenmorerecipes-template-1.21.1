package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.more_recipes.even_more_recipes.workshop.composter.DrumCompostingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for drum composting: the ingredients in a 3-wide grid (repeated entries are shown once with their count), an
 * arrow over the Composter Drum, the items out (two columns) and the Biogas if any.
 */
@ParametersAreNonnullByDefault
public class DrumCompostingCategory extends CreateRecipeCategory<DrumCompostingRecipe> {

    public DrumCompostingCategory(Info<DrumCompostingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<DrumCompostingRecipe> create() {
        return new CreateRecipeCategory.Builder<DrumCompostingRecipe>(DrumCompostingRecipe.class)
            .addTypedRecipes(ComposterDrums.DRUM_COMPOSTING)
            .catalyst(ComposterDrums.DRUM.block()::get)
            .catalyst(ComposterDrums.COMPRESSED_DRUM.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.COMPOSTER_DRUM.block()::get)
            .itemIcon(ComposterDrums.DRUM.block().get())
            .emptyBackground(210, 76)
            .build(WorkshopJEI.id("drum_composting"), DrumCompostingCategory::new);
    }

    /** The recipe's ingredients with equal ones merged: one stack list per distinct ingredient, sized to its count. */
    private static List<List<ItemStack>> grouped(DrumCompostingRecipe recipe) {
        Map<List<Item>, List<ItemStack>> groups = new LinkedHashMap<>();
        Map<List<Item>, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            List<Item> key = Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).toList();
            counts.merge(key, 1, Integer::sum);
            groups.putIfAbsent(key, Arrays.asList(ingredient.getItems()));
        }
        List<List<ItemStack>> out = new ArrayList<>();
        counts.forEach((key, count) -> out.add(groups.get(key).stream().map(stack -> stack.copyWithCount(count)).toList()));
        return out;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, DrumCompostingRecipe recipe, IFocusGroup focuses) {
        int cell = 0;
        for (List<ItemStack> stacks : grouped(recipe)) {
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + (cell % 3) * 19, 10 + (cell / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            cell++;
        }

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 148 + (i % 2) * 19, 10 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        for (FluidStack fluid : recipe.getFluidResults())
            addFluidSlot(builder, 186, 29, fluid);
    }

    @Override
    protected void draw(DrumCompostingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 32);
        AllGuiTextures.JEI_ARROW.render(graphics, 122, 32);
        GuiGameElement.of(ComposterDrums.DRUM.block().get().asItem())
            .scale(1.6)
            .at(90, 6)
            .render(graphics);
    }
}
