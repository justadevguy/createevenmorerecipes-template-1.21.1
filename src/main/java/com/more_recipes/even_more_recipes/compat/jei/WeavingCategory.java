package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.gravel.GravelSupply;
import com.more_recipes.even_more_recipes.workshop.loom.Looms;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshUpkeep;
import com.more_recipes.even_more_recipes.workshop.loom.WeavingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for weaving: the ingredients in a 3-wide grid (repeated entries are shown once with their count), the oil
 * if any, an arrow over the Mechanical Loom, and the results.
 */
@ParametersAreNonnullByDefault
public class WeavingCategory extends CreateRecipeCategory<WeavingRecipe> {

    private final Supplier<? extends Block> machine;

    public WeavingCategory(Info<WeavingRecipe> info, Supplier<? extends Block> machine) {
        super(info);
        this.machine = machine;
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<WeavingRecipe> create() {
        return new CreateRecipeCategory.Builder<WeavingRecipe>(WeavingRecipe.class)
            .addTypedRecipes(Looms.WEAVING)
            .catalyst(Looms.LOOM.block()::get)
            .itemIcon(Looms.LOOM.block().get())
            .emptyBackground(190, 76)
            .build(WorkshopJEI.id("weaving"), info -> new WeavingCategory(info, Looms.LOOM.block()::get));
    }

    /** The Mesh Loom's page: the same layout over its own recipe type. */
    public static CreateRecipeCategory<WeavingRecipe> createMeshWeaving() {
        return new CreateRecipeCategory.Builder<WeavingRecipe>(WeavingRecipe.class)
            .addTypedRecipes(MeshUpkeep.MESH_WEAVING)
            .catalyst(MeshUpkeep.LOOM.block()::get)
            .itemIcon(MeshUpkeep.LOOM.block().get())
            .emptyBackground(190, 76)
            .build(WorkshopJEI.id("mesh_weaving"), info -> new WeavingCategory(info, MeshUpkeep.LOOM.block()::get));
    }

    /** The Rock Breaker's page. */
    public static CreateRecipeCategory<WeavingRecipe> createRockBreaking() {
        return new CreateRecipeCategory.Builder<WeavingRecipe>(WeavingRecipe.class)
            .addTypedRecipes(GravelSupply.ROCK_BREAKING)
            .catalyst(GravelSupply.BREAKER.block()::get)
            .itemIcon(GravelSupply.BREAKER.block().get())
            .emptyBackground(190, 76)
            .build(WorkshopJEI.id("rock_breaking"), info -> new WeavingCategory(info, GravelSupply.BREAKER.block()::get));
    }

    /** The recipe's ingredients with equal ones merged: one stack list per distinct ingredient, sized to its count. */
    private static List<List<ItemStack>> grouped(WeavingRecipe recipe) {
        Map<List<Item>, List<ItemStack>> groups = new LinkedHashMap<>();
        Map<List<Item>, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            List<Item> key = Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).toList();
            counts.merge(key, 1, Integer::sum);
            groups.putIfAbsent(key, Arrays.asList(ingredient.getItems()));
        }
        List<List<ItemStack>> out = new ArrayList<>();
        counts.forEach((key, count) -> out.add(groups.get(key).stream().map(stack -> stack.copyWithCount(count)).toList()));
        return out;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, WeavingRecipe recipe, IFocusGroup focuses) {
        int cell = 0;
        for (List<ItemStack> stacks : grouped(recipe)) {
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + (cell % 3) * 19, 10 + (cell / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            cell++;
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            addFluidSlot(builder, 5 + (cell % 3) * 19, 10 + (cell / 3) * 19, fluid);
            cell++;
        }

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 148 + i * 19, 29)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(WeavingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 32);
        AllGuiTextures.JEI_ARROW.render(graphics, 122, 32);
        GuiGameElement.of(machine.get().asItem())
            .scale(1.6)
            .at(90, 6)
            .render(graphics);
    }
}
