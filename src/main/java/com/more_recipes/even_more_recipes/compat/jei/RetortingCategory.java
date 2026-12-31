package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.RetortingRecipe;
import com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetorts;
import com.more_recipes.even_more_recipes.redstone.retort.RetortRecipes;
import com.more_recipes.even_more_recipes.redstone.retort.RetortTiers;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for retorting (the Cinnabar Retort): the ingredients (with counts) on the left, an arrow under the retort, the
 * fluid and the items on the right, and the minimum temperature with its band name and the time underneath.
 */
@ParametersAreNonnullByDefault
public class RetortingCategory extends CreateRecipeCategory<RetortingRecipe> {

    public RetortingCategory(Info<RetortingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<RetortingRecipe> create() {
        return new CreateRecipeCategory.Builder<RetortingRecipe>(RetortingRecipe.class)
            .addTypedRecipes(RedstoneSynthesis.RETORTING)
            .catalyst(CinnabarRetorts.RETORT.block()::get)
            .catalyst(RetortTiers.COMPRESSED.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.CINNABAR_RETORT.block()::get)
            .catalyst(RetortTiers.PARALLEL.block()::get)
            .catalyst(RetortTiers.ROUTED.block()::get)
            .itemIcon(CinnabarRetorts.RETORT.block().get())
            .emptyBackground(178, 96)
            .build(WorkshopJEI.id("retorting"), RetortingCategory::new);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        super.registerRecipes(registration);
        registration.addItemStackInfo(CinnabarRetorts.RETORT.stack(), Component.translatable("createevenmorerecipes.info.redstone.cinnabar_retort"));
        for (var tier : RetortTiers.tabItems())
            registration.addItemStackInfo(tier, Component.translatable("createevenmorerecipes.info.redstone.cinnabar_retort_tiers"));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, RetortingRecipe recipe, IFocusGroup focuses) {
        List<RetortRecipes.Requirement> requirements = RetortRecipes.requirements(recipe);
        for (int i = 0; i < requirements.size(); i++) {
            RetortRecipes.Requirement requirement = requirements.get(i);
            List<ItemStack> stacks = Arrays.stream(requirement.ingredient().getItems())
                .map(stack -> stack.copyWithCount(requirement.count())).toList();
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + i * 19, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
        }

        FluidStack fluid = recipe.fluidResult();
        int x = 98;
        if (!fluid.isEmpty()) {
            addFluidSlot(builder, x, 30, fluid);
            x += 24;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, x + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(RetortingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 33);
        GuiGameElement.of(CinnabarRetorts.RETORT.block().get().asItem())
            .scale(1.6)
            .at(68, 6)
            .render(graphics);
        net.minecraft.client.gui.Font font = Minecraft.getInstance().font;
        int min = recipe.minTemperature();
        graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.retorting.min", min,
            Component.translatable(TemperatureBand.of(min).langKey())), 5, 56, 0xB05020, false);
        int seconds = Math.max(1, recipe.time() / 20);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.retorting.time", seconds), 5, 68, 0x808080, false);
        if (!recipe.fluidResult().isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.retorting.drain"), 5, 80, 0x808080, false);
    }
}
