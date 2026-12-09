package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveRecipe;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.Autoclaves;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for autoclaving: the item ingredients (identical entries merged into one counted slot) and the input fluid
 * on the left, an arrow under the Autoclave, then up to 4 items (2x2) and up to 2 fluids on the right. The bottom row
 * is Create's heat bar (as on its Mixer page) with the burner that gives the heat: a Blaze Burner for heated and
 * superheated, an Extreme Blaze Burner and "Requires Ultra heat" for {@code ultra} recipes.
 */
@ParametersAreNonnullByDefault
public class AutoclavingCategory extends CreateRecipeCategory<AutoclaveRecipe> {

    /** The purple of the Ultra flames, for the heat text. */
    private static final int ULTRA_COLOR = 0xB07CFF;

    public AutoclavingCategory(Info<AutoclaveRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, AutoclaveRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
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

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStacks(recipe.ultra() ? java.util.List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(), com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack())
                    : java.util.List.of(AllBlocks.BLAZE_BURNER.asStack()));
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(AutoclaveRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        GuiGameElement.of(Autoclaves.AUTOCLAVE_ITEM.get())
            .scale(1.5)
            .at(91, 4)
            .render(graphics);

        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = recipe.ultra() ? Component.translatable("createevenmorerecipes.recipe.autoclaving.ultra")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, recipe.ultra() ? ULTRA_COLOR : heat.getColor(), false);
    }
}
