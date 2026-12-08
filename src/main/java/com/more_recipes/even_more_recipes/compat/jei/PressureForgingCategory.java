package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.forge.ForgingRecipe;
import com.more_recipes.even_more_recipes.industry.forge.PressureForges;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for pressure forging: the item ingredients on the left, an arrow under the Pressure Forge, the results on
 * the right, and Create's heat bar with an Extreme Blaze Burner and "Requires Ultra heat" below (every recipe needs it).
 */
@ParametersAreNonnullByDefault
public class PressureForgingCategory extends CreateRecipeCategory<ForgingRecipe> {

    /** The purple of the Ultra flames, for the heat text. */
    private static final int ULTRA_COLOR = 0xB07CFF;

    public PressureForgingCategory(Info<ForgingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link ForgeJEI}. */
    public static CreateRecipeCategory<ForgingRecipe> create() {
        return new CreateRecipeCategory.Builder<ForgingRecipe>(ForgingRecipe.class)
            .addTypedRecipes(PressureForges.PRESSURE_FORGING)
            .catalyst(PressureForges.PRESSURE_FORGE.block()::get)
            .itemIcon(PressureForges.PRESSURE_FORGE.block().get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "pressure_forging"),
                PressureForgingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ForgingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 14 + i * 19, 31)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 3) * 19, 12 + (o / 3) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
            .addItemStacks(java.util.List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(), com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack()));
    }

    @Override
    protected void draw(ForgingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(PressureForges.PRESSURE_FORGE.block().get().asItem())
            .scale(1.5)
            .at(78, 8)
            .render(graphics);
        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.recipe.autoclaving.ultra"),
            9, 86, ULTRA_COLOR, false);
    }
}
