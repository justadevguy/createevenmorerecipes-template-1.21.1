package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaces;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastSmeltingRecipe;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for blast smelting: the ingredients (with counts) on the left, an arrow under the Blast Furnace, the molten
 * metal and the items on the right, and the minimum temperature with its band name and the time underneath.
 */
@ParametersAreNonnullByDefault
public class BlastSmeltingCategory extends CreateRecipeCategory<BlastSmeltingRecipe> {

    public BlastSmeltingCategory(Info<BlastSmeltingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<BlastSmeltingRecipe> create() {
        return new CreateRecipeCategory.Builder<BlastSmeltingRecipe>(BlastSmeltingRecipe.class)
            .addTypedRecipes(BlastFurnaces.BLAST_SMELTING)
            .catalyst(BlastFurnaces.CONTROLLER.block()::get)
            .catalyst(BlastFurnaces.COMPRESSED_CONTROLLER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4.BLAST_FURNACE_CONTROLLER.block()::get)
            .itemIcon(BlastFurnaces.CONTROLLER.block().get())
            .emptyBackground(178, 96)
            .build(WorkshopJEI.id("blast_smelting"), BlastSmeltingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, BlastSmeltingRecipe recipe, IFocusGroup focuses) {
        List<BlastSmeltingRecipe.Requirement> requirements = recipe.requirements();
        for (int i = 0; i < requirements.size(); i++) {
            BlastSmeltingRecipe.Requirement requirement = requirements.get(i);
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
    protected void draw(BlastSmeltingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 66, 33);
        GuiGameElement.of(BlastFurnaces.CONTROLLER.block().get().asItem())
            .scale(1.6)
            .at(68, 6)
            .render(graphics);
        net.minecraft.client.gui.Font font = Minecraft.getInstance().font;
        int min = recipe.minTemperature();
        graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.blast_smelting.min", min,
            Component.translatable(TemperatureBand.of(min).langKey())), 5, 56, 0xB05020, false);
        int seconds = Math.max(1, recipe.time() / 20);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.blast_smelting.time", seconds), 5, 68, 0x808080, false);
        if (!recipe.fluidResult().isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.blast_smelting.tap"), 5, 80, 0x808080, false);
    }
}
