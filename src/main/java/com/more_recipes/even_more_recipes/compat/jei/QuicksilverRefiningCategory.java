package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.QuicksilverRefiningRecipe;
import com.more_recipes.even_more_recipes.redstone.still.MercuryStills;
import com.more_recipes.even_more_recipes.redstone.still.StillTiers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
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

/**
 * JEI page for quicksilver refining (Mercury Still): the input fluid, an arrow under the still, the output fluid, the
 * time, and Create's heat bar with the burner that gives the heat.
 */
@ParametersAreNonnullByDefault
public class QuicksilverRefiningCategory extends CreateRecipeCategory<QuicksilverRefiningRecipe> {

    public QuicksilverRefiningCategory(Info<QuicksilverRefiningRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<QuicksilverRefiningRecipe> create() {
        return new CreateRecipeCategory.Builder<QuicksilverRefiningRecipe>(QuicksilverRefiningRecipe.class)
            .addTypedRecipes(RedstoneSynthesis.QUICKSILVER_REFINING)
            .catalyst(MercuryStills.STILL.block()::get)
            .catalyst(StillTiers.COMPRESSED.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c.MERCURY_STILL.block()::get)
            .catalyst(StillTiers.PARALLEL.block()::get)
            .catalyst(StillTiers.ROUTED.block()::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .itemIcon(MercuryStills.STILL.block().get())
            .emptyBackground(178, 90)
            .build(WorkshopJEI.id("quicksilver_refining"), QuicksilverRefiningCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, QuicksilverRefiningRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 14, 27, recipe.fluidInput());
        addFluidSlot(builder, 143, 27, recipe.fluidResult());

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 68)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 68)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(QuicksilverRefiningRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 38, 30);
        GuiGameElement.of(MercuryStills.STILL.item().get())
            .scale(1.6)
            .at(68, 12)
            .render(graphics);
        AllGuiTextures.JEI_ARROW.render(graphics, 102, 30);

        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.mercury_still.jei_time", recipe.time() / 20f),
            60, 50, 0x808080, false);
        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 67);
        graphics.drawString(font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 73, heat.getColor(), false);
    }
}
