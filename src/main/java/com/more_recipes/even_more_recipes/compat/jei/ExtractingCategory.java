package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry.extractor.EnchantmentExtractorBlockEntity;
import com.more_recipes.even_more_recipes.industry.extractor.ExtractingRecipe;
import com.more_recipes.even_more_recipes.industry.extractor.Extractors;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for the Enchantment Extractor: an enchanted item (a Sharpness V sword as the example, any enchanted item
 * works), a Book and the Lapis Lazuli go in; the item without its enchantments and the Enchanted Book come out.
 */
@ParametersAreNonnullByDefault
public class ExtractingCategory extends CreateRecipeCategory<ExtractingRecipe> {

    public ExtractingCategory(Info<ExtractingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link SalvagerJEI}. */
    public static CreateRecipeCategory<ExtractingRecipe> create() {
        return new CreateRecipeCategory.Builder<ExtractingRecipe>(ExtractingRecipe.class)
            .addTypedRecipes(Extractors.EXTRACTING)
            .catalyst(Extractors.EXTRACTOR.block()::get)
            .itemIcon(Extractors.EXTRACTOR.block().get())
            .emptyBackground(190, 82)
            .build(SalvagerJEI.id("enchantment_extracting"), ExtractingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ExtractingRecipe recipe, IFocusGroup focuses) {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        var level = Minecraft.getInstance().level;
        if (level != null) {
            var sharpness = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
            EnchantmentHelper.updateEnchantments(sword, mutable -> mutable.set(sharpness, 5));
        }
        List<ItemStack> results = EnchantmentExtractorBlockEntity.extract(sword);

        builder.addSlot(RecipeIngredientRole.INPUT, 6, 8)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStack(sword)
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                Component.translatable("createevenmorerecipes.extractor.jei_item").withStyle(net.minecraft.ChatFormatting.GRAY)));
        List<Ingredient> ingredients = recipe.getIngredients();
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(ingredients.get(0));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 52)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(ingredients.get(1))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                Component.translatable("createevenmorerecipes.extractor.jei_lapis").withStyle(net.minecraft.ChatFormatting.GRAY)));

        builder.addSlot(RecipeIngredientRole.OUTPUT, 130, 18)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStack(results.get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 130, 44)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStack(results.get(1));
    }

    @Override
    protected void draw(ExtractingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 32, 31);
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 31);
        GuiGameElement.of(Extractors.EXTRACTOR.block().get().asItem())
            .scale(1.6)
            .at(62, 22)
            .render(graphics);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.extractor.jei_curses"),
            30, 72, 0x808080, false);
    }
}
