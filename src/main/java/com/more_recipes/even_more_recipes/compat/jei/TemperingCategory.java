package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBaths;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI category for Tempering Bath recipes ({@code createevenmorerecipes:tempering}).
 */
@ParametersAreNonnullByDefault
public class TemperingCategory extends CreateRecipeCategory<TemperingRecipe> {

    public TemperingCategory(Info<TemperingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<TemperingRecipe> create() {
        return new CreateRecipeCategory.Builder<>(TemperingRecipe.class)
            .addTypedRecipes(UtilityAlloys.TEMPERING)
            .catalyst(TemperingBaths.TEMPERING_BATH::get)
            .catalyst(TemperingBaths.COMPRESSED_TEMPERING_BATH::get)
            .itemIcon(TemperingBaths.TEMPERING_BATH.get())
            .emptyBackground(177, 65)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "tempering"), TemperingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, TemperingRecipe recipe, IFocusGroup focuses) {
        Map<Ingredient, Integer> merged = FlotationCategory.merged(recipe.getIngredients());
        int idx = 0;
        for (Map.Entry<Ingredient, Integer> entry : merged.entrySet()) {
            int x = 12 + (idx % 2) * 19;
            int y = 14 + (idx / 2) * 19;
            List<ItemStack> stacks = List.of(entry.getKey().getItems()).stream()
                .map(s -> {
                    ItemStack copy = s.copy();
                    copy.setCount(entry.getValue());
                    return copy;
                }).toList();
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            idx++;
        }

        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        if (!fluids.isEmpty()) {
            addFluidSlot(builder, 54, 24, fluids.get(0));
        }

        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size() && i < 4; i++) {
            int x = 136 + (i % 2) * 19;
            int y = 14 + (i / 2) * 19;
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(TemperingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 92, 42);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 100, 8);
        GuiGameElement.of(TemperingBaths.TEMPERING_BATH.get().defaultBlockState())
            .scale(18)
            .at(94, 26)
            .render(graphics);
    }
}
