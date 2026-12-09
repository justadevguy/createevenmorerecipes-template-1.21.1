package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.compat.jei.FlotationCategory;
import com.more_recipes.even_more_recipes.fluids.glass.GlassMeltingRecipe;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaces;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangers;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStores;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** JEI page for glass melting: the item ingredients on the left, an arrow under the furnace, the Molten Glass on the right and Create's heat bar below. */
@ParametersAreNonnullByDefault
public class GlassMeltingCategory extends CreateRecipeCategory<GlassMeltingRecipe> {

    public GlassMeltingCategory(Info<GlassMeltingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<GlassMeltingRecipe> create() {
        return new CreateRecipeCategory.Builder<GlassMeltingRecipe>(GlassMeltingRecipe.class)
            .addTypedRecipes(GlassTankFurnaces.MELTING)
            .catalyst(GlassTankFurnaces.FURNACE::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(HeatExchangers.HEAT_EXCHANGER::get)
            .catalyst(ThermalStores.STORE::get)
            .itemIcon(GlassTankFurnaces.FURNACE.get())
            .emptyBackground(178, 103)
            .build(CastIronBJEI.id("glass_melting"), GlassMeltingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, GlassMeltingRecipe recipe, IFocusGroup focuses) {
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
        addFluidSlot(builder, 140, 27, recipe.result());

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(GlassMeltingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 70, 33);
        GuiGameElement.of(GlassTankFurnaces.FURNACE_ITEM.get()).scale(1.5).at(71, 4).render(graphics);

        HeatCondition heat = recipe.heat();
        (heat == HeatCondition.NONE ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, heat.getColor(), false);
    }
}
