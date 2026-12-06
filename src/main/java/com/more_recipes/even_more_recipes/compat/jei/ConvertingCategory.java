package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters;
import com.more_recipes.even_more_recipes.foundry.bessemer.ConvertingRecipe;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for converting (the Bessemer Converter): the fluid and the item ingredients (identical entries merged into
 * one counted slot) on the left, an arrow under the converter, the fluid and up to 2 items on the right, and under
 * them what the blow needs: 4 Bellows at full speed and a Hot Blast Stove (the recipe's {@code min_air} is shown when
 * it differs), the minimum temperature with its band name, and the time.
 */
@ParametersAreNonnullByDefault
public class ConvertingCategory extends CreateRecipeCategory<ConvertingRecipe> {

    private static final int WIDTH = 178;
    private static final int TEXT_Y = 60;

    public ConvertingCategory(Info<ConvertingRecipe> info) {
        super(info);
    }

    /** The category; added by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<ConvertingRecipe> create() {
        return new CreateRecipeCategory.Builder<ConvertingRecipe>(ConvertingRecipe.class)
            .addTypedRecipes(BessemerConverters.CONVERTING)
            .catalyst(BessemerConverters.CONVERTER.block()::get)
            .itemIcon(BessemerConverters.CONVERTER.block().get())
            .emptyBackground(WIDTH, 104)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "converting"), ConvertingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ConvertingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 4, 17, recipe.input());
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, 37)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }

        List<FluidStack> fluids = recipe.getFluidResults();
        for (FluidStack fluid : fluids)
            addFluidSlot(builder, 150, 17, fluid);
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 150 - o * 19, 37)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(ConvertingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        AllGuiTextures.JEI_ARROW.render(graphics, 62, 23);
        GuiGameElement.of(BessemerConverters.CONVERTER.item().get())
            .scale(1.5)
            .at(63, 0)
            .render(graphics);

        int y = TEXT_Y;
        Component blast = recipe.minAir() >= 4.0f
            ? Component.translatable("createevenmorerecipes.recipe.converting.needs_blast")
            : Component.translatable("createevenmorerecipes.recipe.converting.needs_blast_air", String.format("%.1f", recipe.minAir()));
        graphics.drawWordWrap(font, blast, 4, y, WIDTH - 8, 0x404040);
        y += font.wordWrapHeight(blast, WIDTH - 8) + 3;
        int min = recipe.minTemperature();
        graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.converting.min_temperature", min,
            Component.translatable(TemperatureBand.of(min).langKey())), 4, y, 0x7A3B00, false);
        y += 11;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.converting.time", recipe.time() / 20),
            4, y, 0x404040, false);
        y += 11;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.converting.lining"), 4, y, 0x7A3B00, false);
    }
}
