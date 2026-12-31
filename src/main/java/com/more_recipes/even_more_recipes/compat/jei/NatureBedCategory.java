package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.nature.bed.BedRecipe;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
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

/**
 * JEI page of the growing beds (Mushroom Cellar {@code cellar_growing}, Kelp Tank {@code tank_growing}): the stock and
 * the water on the left (equal ingredients are shown once with their count), an arrow over the machine, the grown items on
 * the right. One class for both recipe types; the machine and the type are given to {@link #create}.
 */
@ParametersAreNonnullByDefault
public class NatureBedCategory extends CreateRecipeCategory<BedRecipe> {

    private final Block machine;

    public NatureBedCategory(Info<BedRecipe> info, Block machine) {
        super(info);
        this.machine = machine;
    }

    /** The category of one bed type, registered by {@link NatureJEI}. */
    public static CreateRecipeCategory<BedRecipe> create(String id, WorkshopRecipeType type, Block base, Block compressed,
                                                         Block... upgrades) {
        CreateRecipeCategory.Builder<BedRecipe> builder = new CreateRecipeCategory.Builder<BedRecipe>(BedRecipe.class)
            .addTypedRecipes(type)
            .catalyst(() -> base)
            .catalyst(() -> compressed);
        for (Block upgrade : upgrades)
            builder.catalyst(() -> upgrade);
        return builder
            .itemIcon(base)
            .emptyBackground(178, 76)
            .build(NatureJEI.id(id), info -> new NatureBedCategory(info, base));
    }

    private static List<List<ItemStack>> grouped(BedRecipe recipe) {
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
    protected void setRecipe(IRecipeLayoutBuilder builder, BedRecipe recipe, IFocusGroup focuses) {
        int cell = 0;
        for (List<ItemStack> stacks : grouped(recipe)) {
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + cell * 19, 10)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            cell++;
        }
        if (!recipe.getFluidIngredients().isEmpty())
            addFluidSlot(builder, 5, 34, recipe.getFluidIngredients().get(0));
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 128 + i * 19, 28)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(BedRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 62, 31);
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 31);
        GuiGameElement.of(machine.asItem()).scale(1.6).at(70, 6).render(graphics);
    }
}
