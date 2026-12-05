package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry.crucible.CrucibleSmeltingRecipe;
import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for crucible smelting: the item ingredients (identical entries merged into one counted slot) and the
 * optional input fluid on the left, an arrow under the Crucible, then up to 4 items (2x2) and up to 2 fluids on the
 * right. The bottom row is Create's heat bar (as on its Mixer page) with the burner that gives the heat.
 */
@ParametersAreNonnullByDefault
public class CrucibleSmeltingCategory extends CreateRecipeCategory<CrucibleSmeltingRecipe> {

    public CrucibleSmeltingCategory(Info<CrucibleSmeltingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<CrucibleSmeltingRecipe> create() {
        return new CreateRecipeCategory.Builder<CrucibleSmeltingRecipe>(CrucibleSmeltingRecipe.class)
            .addTypedRecipes(Crucibles.SMELTING)
            .catalyst(Crucibles.CRUCIBLE::get)
            .catalyst(Crucibles.COMPRESSED_CRUCIBLE::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(HeatExchangers.HEAT_EXCHANGER::get)
            .itemIcon(Crucibles.CRUCIBLE.get())
            .emptyBackground(178, 103)
            .build(WorkshopJEI.id("crucible_smelting"), CrucibleSmeltingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CrucibleSmeltingRecipe recipe, IFocusGroup focuses) {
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
        if (recipe.hasFluidInput())
            addFluidSlot(builder, 66, 27, recipe.fluidInput());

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
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(CrucibleSmeltingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        GuiGameElement.of(Crucibles.CRUCIBLE_ITEM.get())
            .scale(1.5)
            .at(91, 4)
            .render(graphics);

        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, heat.getColor(), false);
    }
}
