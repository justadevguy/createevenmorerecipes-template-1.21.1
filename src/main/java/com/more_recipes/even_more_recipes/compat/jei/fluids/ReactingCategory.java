package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactingRecipe;
import com.more_recipes.even_more_recipes.fluids.reactor.Reactors;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for reacting: up to 3 fluids and 2 items in, the catalyst (with a "not consumed" note) beside them, an arrow
 * under the Chemical Reactor, up to 2 items and 2 fluids out, and Create's heat bar with the burner that gives the
 * heat (an Extreme Blaze Burner and "Requires Ultra heat" for {@code ultra} recipes).
 */
@ParametersAreNonnullByDefault
public class ReactingCategory extends CreateRecipeCategory<ReactingRecipe> {

    private static final int ULTRA_COLOR = 0xB07CFF;
    private static final int TITANIUM_COLOR = 0x7890B8;

    public ReactingCategory(Info<ReactingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link SteelAJEI}. */
    public static CreateRecipeCategory<ReactingRecipe> create() {
        return new CreateRecipeCategory.Builder<ReactingRecipe>(ReactingRecipe.class)
            .addTypedRecipes(Reactors.REACTING)
            .catalyst(Reactors.REACTOR::get)
            .catalyst(Reactors.COMPRESSED_REACTOR::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CHEMICAL_REACTOR.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids3.chem.Chem.TITANIUM_REACTOR::get) // FE3: also the Titanium-only recipes
            .catalyst(com.more_recipes.even_more_recipes.fluids3.chem.Chem.COMPRESSED_TITANIUM_REACTOR::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER::get)
            .itemIcon(Reactors.REACTOR.get())
            .emptyBackground(178, 103)
            .build(SteelAJEI.id("reacting"), ReactingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ReactingRecipe recipe, IFocusGroup focuses) {
        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        for (int i = 0; i < fluids.size(); i++)
            addFluidSlot(builder, 4 + i * 19, 8, fluids.get(i));

        List<Ingredient> items = recipe.getIngredients();
        for (int i = 0; i < items.size(); i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(items.get(i));

        Ingredient catalyst = recipe.catalyst();
        if (catalyst != null)
            builder.addSlot(RecipeIngredientRole.CATALYST, 52, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(catalyst)
                .addRichTooltipCallback((view, tooltip) -> {
                    tooltip.add(Component.translatable("createevenmorerecipes.jei.reacting.catalyst")
                        .withStyle(ChatFormatting.GOLD));
                    tooltip.add(Component.translatable("createevenmorerecipes.jei.reacting.not_consumed")
                        .withStyle(ChatFormatting.GRAY));
                });

        List<ProcessingOutput> outputs = recipe.getRollableResults();
        for (int o = 0; o < outputs.size(); o++) {
            ProcessingOutput output = outputs.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 130 + o * 19, 17)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        List<FluidStack> results = recipe.getFluidResults();
        for (int f = 0; f < results.size(); f++)
            addFluidSlot(builder, 130 + f * 19, 36, results.get(f));

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStacks(recipe.ultra() ? java.util.List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(), com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack())
                    : java.util.List.of(AllBlocks.BLAZE_BURNER.asStack()));
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(ReactingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 33);
        GuiGameElement.of(recipe.titanium() ? com.more_recipes.even_more_recipes.fluids3.chem.Chem.TITANIUM_REACTOR_ITEM.get()
                : Reactors.REACTOR_ITEM.get())
            .scale(1.5)
            .at(81, 4)
            .render(graphics);
        if (recipe.titanium())
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.reacting.titanium_only"),
                4, 64, TITANIUM_COLOR, false);
        if (recipe.catalyst() != null)
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.reacting.catalyst_label"),
                44, 51, 0x808080, false);

        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = recipe.ultra() ? Component.translatable("createevenmorerecipes.recipe.autoclaving.ultra")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, recipe.ultra() ? ULTRA_COLOR : heat.getColor(), false);
    }
}
