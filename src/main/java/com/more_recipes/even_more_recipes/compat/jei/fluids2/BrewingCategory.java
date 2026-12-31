package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingTiers;
import com.more_recipes.even_more_recipes.fluids2.carbonating.Carbonating;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for brewing (Brewing Kettle) and carbonating (Carbonator): up to 2 fluids and 4 items in, an arrow under the
 * machine, a fluid and an optional item out; the Kettle's page also has Create's heat bar (a recipe without a heat
 * requirement is Cold Brew: no burner, half speed).
 */
@ParametersAreNonnullByDefault
public class BrewingCategory extends CreateRecipeCategory<BrewingRecipe> {

    private final boolean kettle;
    private final net.minecraft.world.level.ItemLike machine;

    public BrewingCategory(Info<BrewingRecipe> info, boolean kettle) {
        this(info, kettle, kettle ? Brewing.KETTLE_ITEM.get() : Carbonating.CARBONATOR_ITEM.get());
    }

    /** {@code machine} is drawn over the arrow (the X5 chemistry categories pass their own machine). */
    public BrewingCategory(Info<BrewingRecipe> info, boolean kettle, net.minecraft.world.level.ItemLike machine) {
        super(info);
        this.kettle = kettle;
        this.machine = machine;
    }

    /** A category of a recipe type that shares the Kettle's layout (no heat bar unless {@code heated}). */
    public static CreateRecipeCategory<BrewingRecipe> chem(String id, com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType type,
                                                           boolean heated, net.minecraft.world.level.ItemLike icon,
                                                           List<java.util.function.Supplier<net.minecraft.world.level.ItemLike>> catalysts) {
        CreateRecipeCategory.Builder<BrewingRecipe> builder = new CreateRecipeCategory.Builder<BrewingRecipe>(BrewingRecipe.class)
            .addTypedRecipes(type);
        for (java.util.function.Supplier<net.minecraft.world.level.ItemLike> catalyst : catalysts)
            builder = builder.catalyst(catalyst);
        if (heated)
            builder = builder.catalyst(AllBlocks.BLAZE_BURNER::get);
        return builder.itemIcon(icon).emptyBackground(178, heated ? 103 : 78)
            .build(BreweryJEI.id(id), info -> new BrewingCategory(info, heated, icon));
    }

    /** The Brewing category, registered by {@link BreweryJEI}. */
    public static CreateRecipeCategory<BrewingRecipe> brewing() {
        return new CreateRecipeCategory.Builder<BrewingRecipe>(BrewingRecipe.class)
            .addTypedRecipes(Brewing.BREWING)
            .catalyst(Brewing.KETTLE::get)
            .catalyst(Brewing.COMPRESSED_KETTLE::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.BREWING_KETTLE.block()::get)
            .catalyst(() -> BrewingTiers.PARALLEL.master().get())
            .catalyst(() -> BrewingTiers.ROUTED.master().get())
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER::get)
            .itemIcon(Brewing.KETTLE.get())
            .emptyBackground(178, 103)
            .build(BreweryJEI.id("brewing"), info -> new BrewingCategory(info, true));
    }

    /** The Carbonating category, registered by {@link BreweryJEI}. */
    public static CreateRecipeCategory<BrewingRecipe> carbonating() {
        return new CreateRecipeCategory.Builder<BrewingRecipe>(BrewingRecipe.class)
            .addTypedRecipes(Carbonating.CARBONATING)
            .catalyst(Carbonating.CARBONATOR::get)
            .itemIcon(Carbonating.CARBONATOR.get())
            .emptyBackground(178, 78)
            .build(BreweryJEI.id("carbonating"), info -> new BrewingCategory(info, false));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, BrewingRecipe recipe, IFocusGroup focuses) {
        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        for (int i = 0; i < fluids.size(); i++)
            addFluidSlot(builder, 4 + i * 19, 8, fluids.get(i));

        List<Ingredient> items = recipe.getIngredients();
        for (int i = 0; i < items.size(); i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(items.get(i));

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

        if (!kettle)
            return;
        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(BrewingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 33);
        GuiGameElement.of(machine.asItem())
            .scale(1.5)
            .at(81, 4)
            .render(graphics);
        if (!kettle)
            return;
        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = noHeat ? Component.translatable("createevenmorerecipes.jei.brewing.cold_brew")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, heat.getColor(), false);
    }
}
