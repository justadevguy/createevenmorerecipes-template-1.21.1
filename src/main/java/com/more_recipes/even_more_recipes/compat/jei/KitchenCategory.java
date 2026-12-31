package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks;
import com.more_recipes.even_more_recipes.millworks.kitchen.PressureCookingRecipe;
import com.more_recipes.even_more_recipes.millworks.kitchen.RenderingRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page of the Kitchen machines (pressure cooking, rendering): the ingredients in a 3-wide grid (a repeated entry is
 * shown once with its count) and the water, an arrow over the machine, the results, and Create's heat bar with the
 * burner that gives the heat.
 */
@ParametersAreNonnullByDefault
public abstract class KitchenCategory<R extends ProcessingRecipe<?, ?>> extends CreateRecipeCategory<R> {

    protected KitchenCategory(Info<R> info) {
        super(info);
    }

    /** The machine drawn between the arrows. */
    protected abstract ItemStack machine();

    /** The Pressure Cooker's category, registered by {@link MillworksKitchenJEI}. */
    public static CreateRecipeCategory<PressureCookingRecipe> pressureCooking() {
        return new CreateRecipeCategory.Builder<PressureCookingRecipe>(PressureCookingRecipe.class)
            .addTypedRecipes(KitchenWorks.PRESSURE_COOKING)
            .catalyst(KitchenWorks.PRESSURE_COOKER.block()::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .itemIcon(KitchenWorks.PRESSURE_COOKER.block().get())
            .emptyBackground(190, 90)
            .build(WorkshopJEI.id("pressure_cooking"), info -> new KitchenCategory<>(info) {
                @Override
                protected ItemStack machine() {
                    return KitchenWorks.PRESSURE_COOKER.stack();
                }
            });
    }

    /** The Rendering Vat's category, registered by {@link MillworksKitchenJEI}. */
    public static CreateRecipeCategory<RenderingRecipe> rendering() {
        return new CreateRecipeCategory.Builder<RenderingRecipe>(RenderingRecipe.class)
            .addTypedRecipes(KitchenWorks.RENDERING)
            .catalyst(KitchenWorks.RENDERING_VAT.block()::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .itemIcon(KitchenWorks.RENDERING_VAT.block().get())
            .emptyBackground(190, 90)
            .build(WorkshopJEI.id("rendering"), info -> new KitchenCategory<>(info) {
                @Override
                protected ItemStack machine() {
                    return KitchenWorks.RENDERING_VAT.stack();
                }
            });
    }

    /**
     * A category for one of the Culinary kitchen stations (Proofing Cabinet, Brick Oven, Deep Fryer, Noodle Press, Plating
     * Station): the same page as the Pressure Cooker's, with the heat bar and a Blaze Burner catalyst only when {@code heated}.
     * The title key is {@code createevenmorerecipes.recipe.<id>}.
     */
    @SafeVarargs
    public static <R extends ProcessingRecipe<?, ?>> CreateRecipeCategory<R> station(Class<R> recipeClass, IRecipeTypeInfo type,
            String id, Supplier<? extends Block> block, Supplier<ItemStack> machine, boolean heated,
            Supplier<? extends Block>... twins) {
        CreateRecipeCategory.Builder<R> builder = new CreateRecipeCategory.Builder<R>(recipeClass)
            .addTypedRecipes(type)
            .catalyst(block::get);
        for (Supplier<? extends Block> twin : twins)  // the Compressed / Supercompressed twins (Culinary chat 5)
            builder.catalyst(twin::get);
        if (heated)
            builder.catalyst(AllBlocks.BLAZE_BURNER::get);
        return builder.itemIcon(block.get())
            .emptyBackground(190, 90)
            .build(WorkshopJEI.id(id), info -> new KitchenCategory<>(info) {
                @Override
                protected ItemStack machine() {
                    return machine.get();
                }
            });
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
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 130 + (i % 2) * 19, 10 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        for (int i = 0; i < recipe.getFluidResults().size(); i++) {
            int slot = items.size() + i;
            addFluidSlot(builder, 130 + (slot % 2) * 19, 10 + (slot / 2) * 19, recipe.getFluidResults().get(i));
        }

        HeatCondition heat = recipe.getRequiredHeat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 68)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 68)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(R recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 62, 20);
        GuiGameElement.of(machine())
            .scale(1.6)
            .at(86, 6)
            .render(graphics);
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 20);

        HeatCondition heat = recipe.getRequiredHeat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 67);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 73, heat.getColor(), false);
    }
}
