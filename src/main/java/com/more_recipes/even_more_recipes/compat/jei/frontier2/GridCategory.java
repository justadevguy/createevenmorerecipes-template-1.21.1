package com.more_recipes.even_more_recipes.compat.jei.frontier2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.workshop.machine.kit.KitRecipe;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * JEI page of a Workshop-base machine of the Frontier + Workshop expansion (Retting Tank, Spinning Wheel): the ingredients in a
 * 3-wide grid (repeated entries are shown once with their count), the fluid input if any, an arrow over the machine, then the
 * item results and the fluid result.
 */
@ParametersAreNonnullByDefault
public class GridCategory<R extends ProcessingRecipe<SingleRecipeInput, ?>> extends CreateRecipeCategory<R> {

    private final Supplier<? extends Block> machine;

    public GridCategory(Info<R> info, Supplier<? extends Block> machine) {
        super(info);
        this.machine = machine;
    }

    /**
     * One category: {@code name} is the recipe type's path (title key {@code createevenmorerecipes.recipe.<name>});
     * {@code twins} are further catalysts (the Compressed machine).
     */
    @SafeVarargs
    public static <R extends ProcessingRecipe<SingleRecipeInput, ?>> CreateRecipeCategory<R> create(
        Class<R> recipeClass, IRecipeTypeInfo type, Supplier<? extends Block> machine, String name, Supplier<? extends Block>... twins) {
        CreateRecipeCategory.Builder<R> builder = new CreateRecipeCategory.Builder<R>(recipeClass)
            .addTypedRecipes(type)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(190, 76);
        for (Supplier<? extends Block> twin : twins)
            builder.catalyst(twin::get);
        return builder.build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name),
            info -> new GridCategory<>(info, machine));
    }

    /** The recipe's ingredients with equal ones merged: one stack list per distinct ingredient, sized to its count. */
    private static List<List<ItemStack>> grouped(ProcessingRecipe<?, ?> recipe) {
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
    protected void setRecipe(IRecipeLayoutBuilder builder, R recipe, IFocusGroup focuses) {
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
        int top = items.size() + recipe.getFluidResults().size() > 4 ? 10 : 20; // three rows start higher
        int out = 0;
        for (ProcessingOutput output : items) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 148 + (out % 2) * 19, top + (out / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
            out++;
        }
        for (FluidStack fluid : recipe.getFluidResults()) {
            addFluidSlot(builder, 148 + (out % 2) * 19, top + (out / 2) * 19, fluid);
            out++;
        }
    }

    @Override
    protected void draw(R recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 32);
        AllGuiTextures.JEI_ARROW.render(graphics, 122, 32);
        GuiGameElement.of(machine.get().asItem())
            .scale(1.6)
            .at(90, 6)
            .render(graphics);
        Font font = Minecraft.getInstance().font;
        HeatCondition heat = recipe.getRequiredHeat();
        KitRecipe kit = recipe instanceof KitRecipe own ? own : null;
        if (kit != null && kit.ultra())
            graphics.drawCenteredString(font, Component.translatable("createevenmorerecipes.machine_kit.jei_ultra"), 103, 50, 0xFF8A3C);
        else if (heat != HeatCondition.NONE)
            graphics.drawCenteredString(font, CreateLang.translateDirect(heat.getTranslationKey()), 103, 50, heat.getColor());
        if (kit != null && kit.cold() != ColdLevel.NONE)
            graphics.drawCenteredString(font, Component.translatable("createevenmorerecipes.machine_kit.cold",
                Component.translatable("createevenmorerecipes.cold." + kit.cold().key())), 103, 62, 0x9CD8F0);
    }
}
