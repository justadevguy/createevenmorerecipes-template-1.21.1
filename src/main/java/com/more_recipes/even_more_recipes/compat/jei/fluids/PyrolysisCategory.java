package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.jei.FlotationCategory;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.PyrolysisRecipe;
import com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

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
import net.neoforged.neoforge.fluids.FluidStack;

/** JEI page for pyrolysis: up to 4 items in on the left, up to 4 items and 2 fluids out on the right, the heat bar below. */
@ParametersAreNonnullByDefault
public class PyrolysisCategory extends CreateRecipeCategory<PyrolysisRecipe> {

    public PyrolysisCategory(Info<PyrolysisRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<PyrolysisRecipe> create() {
        return new CreateRecipeCategory.Builder<PyrolysisRecipe>(PyrolysisRecipe.class)
            .addTypedRecipes(Pyrolysis.PYROLYSIS)
            .catalyst(Pyrolysis.RETORT::get)
            .catalyst(Pyrolysis.COMPRESSED_RETORT::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c.PYROLYSIS_RETORT.block()::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(HeatExchangers.HEAT_EXCHANGER::get)
            .catalyst(SulfurBurners.SULFUR_BURNER::get)
            .itemIcon(Pyrolysis.RETORT.get())
            .emptyBackground(178, 103)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "pyrolysis"), PyrolysisCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, PyrolysisRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 2) * 19, 17 + (i / 2) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 100 + (o % 2) * 19, 17 + (o / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        List<FluidStack> fluids = recipe.getFluidResults();
        for (int f = 0; f < fluids.size(); f++)
            addFluidSlot(builder, 141 + f * 19, 17, fluids.get(f));

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(PyrolysisRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 60, 21);
        GuiGameElement.of(Pyrolysis.RETORT_ITEM.get()).scale(1.5).at(58, 40).render(graphics);
        HeatCondition heat = recipe.heat();
        (heat == HeatCondition.NONE ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, heat.getColor(), false);
    }
}
