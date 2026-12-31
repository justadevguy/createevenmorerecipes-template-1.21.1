package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.hardware.coil.CoilWinders;
import com.more_recipes.even_more_recipes.hardware.coil.CoilingRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for coiling: the item ingredients (repeated entries merged into a count) on the left, an arrow under the Coil
 * Winder, the products on the right. Like {@link HobbingCategory} without the Hob.
 */
@ParametersAreNonnullByDefault
public class CoilingCategory extends CreateRecipeCategory<CoilingRecipe> {

    public CoilingCategory(Info<CoilingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<CoilingRecipe> create() {
        return new CreateRecipeCategory.Builder<CoilingRecipe>(CoilingRecipe.class)
            .addTypedRecipes(CoilWinders.COILING)
            .catalyst(CoilWinders.COIL_WINDER.block()::get)
            .catalyst(CoilWinders.COMPRESSED_COIL_WINDER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.COIL_WINDER.block()::get)
            .catalyst(CoilWinders.PARALLEL_COIL_WINDER.block()::get)
            .catalyst(CoilWinders.ROUTED_COIL_WINDER.block()::get)
            .itemIcon(CoilWinders.COIL_WINDER.block().get())
            .emptyBackground(178, 100)
            .build(FabricationJEI.id("coiling"), CoilingCategory::new);
    }

    static void registerInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(CoilWinders.COIL_WINDER.stack(), CoilWinders.COMPRESSED_COIL_WINDER.stack(),
            CoilWinders.PARALLEL_COIL_WINDER.stack(), CoilWinders.ROUTED_COIL_WINDER.stack()),
            Component.translatable("createevenmorerecipes.info.hardware.coil_winder"));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CoilingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + (i % 4) * 19, 12 + (i / 4) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 31 + o * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(CoilingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 34);
        GuiGameElement.of(CoilWinders.COIL_WINDER.block().get().asItem())
            .scale(1.5)
            .at(98, 8)
            .render(graphics);
        int ticks = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 100;
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.coil_winder.jei_time", String.format("%.1f", ticks / 20f)),
            6, 84, 0x808080, false);
    }
}
