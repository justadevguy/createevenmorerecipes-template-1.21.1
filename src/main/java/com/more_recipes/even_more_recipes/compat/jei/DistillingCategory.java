package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.Distillation;
import com.more_recipes.even_more_recipes.industry.distillation.DistillingRecipe;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for distilling: the input fluid at the bottom left, an arrow into a drawn tower (base plus one segment per fluid
 * result), the fluid results stacked by level (level 1 at the bottom) each labelled with the tower height it needs
 * ("Level 2+"), the item results on the right, and Create's heat bar at the bottom as on its Mixer page.
 */
@ParametersAreNonnullByDefault
public class DistillingCategory extends CreateRecipeCategory<DistillingRecipe> {

    private static final int LEVEL_Y = 52;
    private static final int LEVEL_STEP = 22;

    public DistillingCategory(Info<DistillingRecipe> info) {
        super(info);
    }

    /** The category; added by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<DistillingRecipe> create() {
        return new CreateRecipeCategory.Builder<DistillingRecipe>(DistillingRecipe.class)
            .addTypedRecipes(Distillation.DISTILLING)
            .catalyst(Distillation.COLUMN::get)
            .catalyst(Distillation.SEGMENT::get)
            .itemIcon(Distillation.COLUMN.get())
            .emptyBackground(178, 103)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "distilling"), DistillingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, DistillingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 4, LEVEL_Y, recipe.input());

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int k = 0; k < fluids.size(); k++)
            addFluidSlot(builder, 92, LEVEL_Y - k * LEVEL_STEP, fluids.get(k));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 154, LEVEL_Y - i * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        HeatCondition heat = recipe.getRequiredHeat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(DistillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 23, LEVEL_Y + 4);

        // The tower: the base under the arrow's end, one segment per fluid result above it.
        int levels = recipe.fullHeight();
        int x = 68;
        int baseY = LEVEL_Y + 2;
        GuiGameElement.of(Distillation.COLUMN_ITEM.get()).at(x, baseY).render(graphics);
        for (int k = 1; k <= levels; k++)
            GuiGameElement.of(Distillation.SEGMENT_ITEM.get()).at(x, baseY - k * 14).render(graphics);

        Font font = Minecraft.getInstance().font;
        List<FluidStack> fluids = recipe.getFluidResults();
        for (int k = 0; k < fluids.size(); k++)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.distilling.level", k + 1),
                112, LEVEL_Y - k * LEVEL_STEP + 5, 0x404040, false);

        HeatCondition heat = recipe.getRequiredHeat();
        (heat == HeatCondition.NONE ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        graphics.drawString(font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 86, heat.getColor(), false);
    }
}
