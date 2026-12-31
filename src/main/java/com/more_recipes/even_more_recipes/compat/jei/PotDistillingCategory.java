package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.frontier.still.PotDistillingRecipe;
import com.more_recipes.even_more_recipes.frontier.still.PotStills;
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
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for pot distilling: the input fluid on the left, an arrow under the Pot Still, up to two fluids and an
 * item (with its chance) on the right. The bottom row is Create's heat bar (as on its Mixer page) with the burner that
 * gives the heat.
 */
@ParametersAreNonnullByDefault
public class PotDistillingCategory extends CreateRecipeCategory<PotDistillingRecipe> {

    public PotDistillingCategory(Info<PotDistillingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<PotDistillingRecipe> create() {
        return new CreateRecipeCategory.Builder<PotDistillingRecipe>(PotDistillingRecipe.class)
            .addTypedRecipes(PotStills.POT_DISTILLING)
            .catalyst(PotStills.STILL.block()::get)
            .catalyst(PotStills.COMPRESSED_STILL.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.POT_STILL.block()::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .itemIcon(PotStills.STILL.block().get())
            .emptyBackground(178, 90)
            .build(WorkshopJEI.id("pot_distilling"), PotDistillingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, PotDistillingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 14, 27, recipe.fluidInput());

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int f = 0; f < fluids.size(); f++)
            addFluidSlot(builder, 113, 16 + f * 19, fluids.get(f));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 143, 16 + o * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 68)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 68)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(PotDistillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 38, 30);
        GuiGameElement.of(PotStills.STILL.item().get())
            .scale(1.6)
            .at(60, 12)
            .render(graphics);
        AllGuiTextures.JEI_ARROW.render(graphics, 86, 30);

        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 67);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 73, heat.getColor(), false);
    }
}
