package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.frontier.kiln.KilnFiringRecipe;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;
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
 * JEI page for kiln firing: the material (and the glaze below it, when the recipe has one) on the left, an arrow over
 * the Pottery Kiln, the Creosote (if any) and the items on the right, and the cycle's time underneath.
 */
@ParametersAreNonnullByDefault
public class KilnFiringCategory extends CreateRecipeCategory<KilnFiringRecipe> {

    public KilnFiringCategory(Info<KilnFiringRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<KilnFiringRecipe> create() {
        return new CreateRecipeCategory.Builder<KilnFiringRecipe>(KilnFiringRecipe.class)
            .addTypedRecipes(PotteryKilns.KILN_FIRING)
            .catalyst(PotteryKilns.KILN.block()::get)
            .catalyst(PotteryKilns.COMPRESSED_KILN.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.POTTERY_KILN.block()::get)
            .itemIcon(PotteryKilns.KILN.block().get())
            .emptyBackground(200, 80)
            .build(WorkshopJEI.id("kiln_firing"), KilnFiringCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, KilnFiringRecipe recipe, IFocusGroup focuses) {
        int count = recipe.materialCount();
        List<ItemStack> materials = Arrays.stream(recipe.material().getItems()).map(stack -> stack.copyWithCount(count)).toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 15, recipe.glaze() == null ? 30 : 20)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(materials);
        if (recipe.glaze() != null)
            builder.addSlot(RecipeIngredientRole.INPUT, 15, 42)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.glaze());

        int x = 110;
        FluidStack fluid = recipe.fluidResult();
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
    protected void draw(KilnFiringRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 33);
        AllGuiTextures.JEI_ARROW.render(graphics, 78, 33);
        GuiGameElement.of(PotteryKilns.KILN.block().get().asItem())
            .scale(1.6)
            .at(52, 6)
            .render(graphics);
        int ticks = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 100;
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.kiln_firing.time", ticks / 20),
            15, 66, 0x808080, false);
        if (recipe.glaze() != null)
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.kiln_firing.glaze"),
                36, 46, 0x808080, false);
    }
}
