package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.infuser.ChargeInfusers;
import com.more_recipes.even_more_recipes.redstone.infuser.InfuserTiers;
import com.more_recipes.even_more_recipes.redstone.recipe.ChargeInfusingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** JEI page for charge infusing: the item on the left, an arrow over the Charge Infuser, the result and "Needs N RPM". */
@ParametersAreNonnullByDefault
public class ChargeInfusingCategory extends CreateRecipeCategory<ChargeInfusingRecipe> {

    public ChargeInfusingCategory(Info<ChargeInfusingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<ChargeInfusingRecipe> create() {
        return new CreateRecipeCategory.Builder<ChargeInfusingRecipe>(ChargeInfusingRecipe.class)
            .addTypedRecipes(RedstoneSynthesis.CHARGE_INFUSING)
            .catalyst(ChargeInfusers.INFUSER.block()::get)
            .catalyst(InfuserTiers.COMPRESSED.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.CHARGE_INFUSER.block()::get)
            .catalyst(InfuserTiers.PARALLEL.block()::get)
            .catalyst(InfuserTiers.ROUTED.block()::get)
            .itemIcon(ChargeInfusers.INFUSER.block().get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "charge_infusing"), ChargeInfusingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChargeInfusingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.getIngredients().get(0));
        ProcessingOutput output = recipe.getRollableResults().get(0);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 30)
            .setBackground(getRenderedSlot(output), -1, -1)
            .addItemStack(output.getStack())
            .addRichTooltipCallback(addStochasticTooltip(output));
    }

    @Override
    protected void draw(ChargeInfusingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 110, 33);
        GuiGameElement.of(ChargeInfusers.INFUSER.block().get().asItem())
            .scale(1.6)
            .at(65, 6)
            .render(graphics);
        Component text = Component.translatable("createevenmorerecipes.jei.charge_infusing.needs", recipe.minSpeed());
        graphics.drawString(Minecraft.getInstance().font, text, 6, 62, 0xFF808080, false);
    }
}
