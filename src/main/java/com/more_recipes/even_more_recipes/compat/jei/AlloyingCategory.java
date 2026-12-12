package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;
import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyHearths;
import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI category for Alloy Hearth recipes ({@code createevenmorerecipes:alloying}).
 */
@ParametersAreNonnullByDefault
public class AlloyingCategory extends CreateRecipeCategory<AlloyingRecipe> {

    public AlloyingCategory(Info<AlloyingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<AlloyingRecipe> create() {
        return new CreateRecipeCategory.Builder<>(AlloyingRecipe.class)
            .addTypedRecipes(UtilityAlloys.ALLOYING)
            .catalyst(AlloyHearths.ALLOY_HEARTH::get)
            .catalyst(AlloyHearths.COMPRESSED_ALLOY_HEARTH::get)
            .itemIcon(AlloyHearths.ALLOY_HEARTH.get())
            .emptyBackground(177, 70)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "alloying"), AlloyingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, AlloyingRecipe recipe, IFocusGroup focuses) {
        Map<Ingredient, Integer> merged = FlotationCategory.merged(recipe.getIngredients());
        int idx = 0;
        for (Map.Entry<Ingredient, Integer> entry : merged.entrySet()) {
            int x = 10 + (idx % 3) * 19;
            int y = 8 + (idx / 3) * 19;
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
            addFluidSlot(builder, 67, 27, fluids.get(0));
        }

        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size() && i < 4; i++) {
            int x = 134 + (i % 2) * 19;
            int y = 16 + (i / 2) * 19;
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(AlloyingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 94, 42);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 102, 8);
        GuiGameElement.of(AlloyHearths.ALLOY_HEARTH.get().defaultBlockState())
            .scale(18)
            .at(96, 26)
            .render(graphics);

        HeatCondition heat = recipe.getRequiredHeat();
        if (heat != HeatCondition.NONE) {
            AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 52);
            graphics.drawString(Minecraft.getInstance().font,
                CreateLang.translateDirect(heat.getTranslationKey()),
                9, 57, heat.getColor(), false);
        }
    }
}
