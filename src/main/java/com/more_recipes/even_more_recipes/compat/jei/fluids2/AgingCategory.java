package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids2.cask.AgingRecipe;
import com.more_recipes.even_more_recipes.fluids2.cask.CaskBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.cask.Casks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for aging (Wooden Casks): up to 2 fluids and 2 items in, the aged fluid out, the aging time in in-game days /
 * hours and the casks (woods) that may run it.
 */
@ParametersAreNonnullByDefault
public class AgingCategory extends CreateRecipeCategory<AgingRecipe> {

    public AgingCategory(Info<AgingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<AgingRecipe> create() {
        CreateRecipeCategory.Builder<AgingRecipe> builder = new CreateRecipeCategory.Builder<>(AgingRecipe.class)
            .addTypedRecipes(Casks.AGING);
        for (String wood : Casks.WOODS) {
            var block = Casks.CASKS.get(wood);
            builder.catalyst(block::get);
        }
        return builder
            .catalyst(Casks.LARGE_CASK::get)
            .itemIcon(Casks.CASKS.get("oak").get())
            .emptyBackground(178, 84)
            .build(BreweryJEI.id("aging"), AgingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, AgingRecipe recipe, IFocusGroup focuses) {
        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        for (int i = 0; i < fluids.size(); i++)
            addFluidSlot(builder, 4 + i * 19, 8, fluids.get(i));
        List<Ingredient> items = recipe.getIngredients();
        // a repeated entry is a count: show each distinct ingredient once (JEI shows the count on the slot's tooltip)
        List<Ingredient> shown = new ArrayList<>();
        for (Ingredient ingredient : items)
            if (!shown.contains(ingredient))
                shown.add(ingredient);
        for (int i = 0; i < shown.size(); i++) {
            Ingredient ingredient = shown.get(i);
            int count = (int) items.stream().filter(ingredient::equals).count();
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(ingredient)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                    Component.translatable("createevenmorerecipes.jei.aging.count", count)));
        }
        addFluidSlot(builder, 130, 17, recipe.result());
    }

    @Override
    protected void draw(AgingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 33);
        GuiGameElement.of(Casks.CASK_ITEMS.get("oak").get()).scale(1.5).at(81, 4).render(graphics);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.aging.time",
            CaskBlockEntity.duration(recipe.ticks())), 4, 58, 0x7F7F7F, false);
        List<String> woods = recipe.woods().isEmpty() ? Casks.WOODS : recipe.woods();
        List<Component> names = new ArrayList<>();
        for (String wood : woods)
            names.add(Casks.CASKS.get(wood).get().getName());
        Component joined = Component.empty();
        for (int i = 0; i < names.size(); i++)
            joined = Component.empty().append(joined).append(i == 0 ? Component.empty() : Component.literal(", "))
                .append(names.get(i));
        graphics.drawString(font, recipe.woods().isEmpty()
            ? Component.translatable("createevenmorerecipes.jei.aging.any_cask")
            : Component.translatable("createevenmorerecipes.jei.aging.woods", joined), 4, 70, 0x7F7F7F, false);
    }
}
