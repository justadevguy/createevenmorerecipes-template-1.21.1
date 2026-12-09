package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.compat.jei.FlotationCategory;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixingRecipe;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** JEI page for concrete mixing: the item ingredients (repeats merged into counts) and the water on the left, the Mixer in the middle, Liquid Concrete on the right. */
@ParametersAreNonnullByDefault
public class ConcreteMixingCategory extends CreateRecipeCategory<ConcreteMixingRecipe> {

    public ConcreteMixingCategory(Info<ConcreteMixingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<ConcreteMixingRecipe> create() {
        return new CreateRecipeCategory.Builder<ConcreteMixingRecipe>(ConcreteMixingRecipe.class)
            .addTypedRecipes(ConcreteWorks.MIXING)
            .catalyst(ConcreteWorks.MIXER.block()::get)
            .itemIcon(ConcreteWorks.MIXER.block().get())
            .emptyBackground(178, 72)
            .build(CastIronBJEI.id("concrete_mixing"), ConcreteMixingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ConcreteMixingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            addFluidSlot(builder, 4 + i * 19, 30, fluid);
            i++;
        }
        recipe.getFluidResults().forEach(result -> addFluidSlot(builder, 150, 30, result));
    }

    @Override
    protected void draw(ConcreteMixingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 108, 33);
        GuiGameElement.of(ConcreteWorks.MIXER.item().get()).scale(1.4).at(86, 2).render(graphics);
    }
}
