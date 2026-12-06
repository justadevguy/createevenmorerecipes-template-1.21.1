package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingRecipe;
import com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI page for galvanizing (FR10): the part and the molten zinc one part uses on the left, an arrow under the
 * Galvanizing Vat, the galvanized part on the right, and Create's heat bar with a Blaze Burner and "Requires Heated"
 * below (the vat always needs it). Also holds the vat's info page.
 */
@ParametersAreNonnullByDefault
public class GalvanizingCategory extends CreateRecipeCategory<GalvanizingRecipe> {

    public GalvanizingCategory(Info<GalvanizingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<GalvanizingRecipe> create() {
        return new CreateRecipeCategory.Builder<GalvanizingRecipe>(GalvanizingRecipe.class)
            .addTypedRecipes(GalvanizingVats.GALVANIZING)
            .catalyst(GalvanizingVats.VAT::get)
            .itemIcon(GalvanizingVats.VAT.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "galvanizing"), GalvanizingCategory::new);
    }

    /** The vat's info page ({@code createevenmorerecipes.info.frontier.galvanizing_vat}); numbers copied by hand from the code. */
    static void registerInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(GalvanizingVats.VAT_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.galvanizing_vat"));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, GalvanizingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 14, 12)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.ingredient());
        addFluidSlot(builder, 14, 40, recipe.bath());
        ProcessingOutput output = recipe.getRollableResults().get(0);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 26)
            .setBackground(getRenderedSlot(output), -1, -1)
            .addItemStack(output.getStack());
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
            .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
    }

    @Override
    protected void draw(GalvanizingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 45, 30);
        AllGuiTextures.JEI_ARROW.render(graphics, 110, 30);
        GuiGameElement.of(GalvanizingVats.VAT_ITEM.get())
            .scale(1.8)
            .at(66, 6)
            .render(graphics);
        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.recipe.galvanizing.heat"),
            9, 86, HeatCondition.HEATED.getColor(), false);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.galvanizing.time", recipe.time() / 20f),
            14, 64, 0xFF808080, false);
    }
}
