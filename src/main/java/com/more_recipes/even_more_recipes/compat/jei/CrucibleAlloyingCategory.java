package com.more_recipes.even_more_recipes.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.crucible.AlloyCrucibles;
import com.more_recipes.even_more_recipes.frontier.crucible.CrucibleAlloyingRecipe;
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
 * JEI category for {@code createevenmorerecipes:crucible_alloying} (Alloy Crucible, FR23).
 */
@ParametersAreNonnullByDefault
public class CrucibleAlloyingCategory extends CreateRecipeCategory<CrucibleAlloyingRecipe> {

    public CrucibleAlloyingCategory(Info<CrucibleAlloyingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<CrucibleAlloyingRecipe> create() {
        return new CreateRecipeCategory.Builder<CrucibleAlloyingRecipe>(CrucibleAlloyingRecipe.class)
            .addTypedRecipes(AlloyCrucibles.ALLOYING)
            .catalyst(AlloyCrucibles.CRUCIBLE::get)
            .itemIcon(AlloyCrucibles.CRUCIBLE.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "crucible_alloying"), CrucibleAlloyingCategory::new);
    }

    static void registerInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(AlloyCrucibles.CRUCIBLE_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.alloy_crucible"));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CrucibleAlloyingRecipe recipe, IFocusGroup focuses) {
        var ings = recipe.itemIngredients();
        for (int i = 0; i < ings.size(); i++) {
            int x = 10 + (i % 2) * 19;
            int y = 12 + (i / 2) * 19;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(ings.get(i));
        }
        if (!recipe.fluidIngredients().isEmpty()) {
            addFluidSlot(builder, 10, 52, recipe.fluidIngredients().get(0));
        }
        var results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            ProcessingOutput output = results.get(i);
            int x = 132 + (i % 2) * 19;
            int y = 20 + (i / 2) * 19;
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack());
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
            .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
    }

    @Override
    protected void draw(CrucibleAlloyingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 52, 30);
        AllGuiTextures.JEI_ARROW.render(graphics, 104, 30);
        GuiGameElement.of(AlloyCrucibles.CRUCIBLE_ITEM.get())
            .scale(1.8)
            .at(68, 8)
            .render(graphics);
        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        HeatCondition heat = recipe.requiredHeat();
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable(heat == HeatCondition.SUPERHEATED
                ? "createevenmorerecipes.recipe.crucible_alloying.superheated"
                : "createevenmorerecipes.recipe.galvanizing.heat"),
            9, 86, heat.getColor(), false);
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.recipe.galvanizing.time", recipe.time() / 20f),
            52, 64, 0xFF808080, false);
    }
}
