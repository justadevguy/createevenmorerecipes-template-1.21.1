package com.more_recipes.even_more_recipes.compat.jei.industry2;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry2.world.press.EnchantPressingRecipe;
import com.more_recipes.even_more_recipes.industry2.world.press.EnchantmentPressBlockEntity;
import com.more_recipes.even_more_recipes.industry2.world.press.EnchantmentPresses;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** JEI page for the Enchantment Press: two Sharpness IV books and 3 Lapis Lazuli make a Sharpness V book (the example). */
@ParametersAreNonnullByDefault
public class EnchantPressingCategory extends CreateRecipeCategory<EnchantPressingRecipe> {

    public EnchantPressingCategory(Info<EnchantPressingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<EnchantPressingRecipe> create() {
        return new CreateRecipeCategory.Builder<EnchantPressingRecipe>(EnchantPressingRecipe.class)
            .addTypedRecipes(EnchantmentPresses.PRESSING)
            .catalyst(EnchantmentPresses.PRESS.block()::get)
            .itemIcon(EnchantmentPresses.PRESS.block().get())
            .emptyBackground(190, 60)
            .build(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID, "enchantment_pressing"), EnchantPressingCategory::new);
    }

    private static ItemStack book(int level) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        var mc = Minecraft.getInstance().level;
        if (mc != null) {
            var sharpness = mc.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            m.set(sharpness, level);
            book.set(DataComponents.STORED_ENCHANTMENTS, m.toImmutable());
        }
        return book;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, EnchantPressingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 6).setBackground(getRenderedSlot(), -1, -1).addItemStack(book(4));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 24).setBackground(getRenderedSlot(), -1, -1).addItemStack(book(4));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 42).setBackground(getRenderedSlot(), -1, -1)
            .addItemStack(new ItemStack(Items.LAPIS_LAZULI, EnchantmentPressBlockEntity.LAPIS_COST));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 140, 24).setBackground(getRenderedSlot(), -1, -1).addItemStack(book(5));
    }

    @Override
    protected void draw(EnchantPressingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 40, 25);
        AllGuiTextures.JEI_ARROW.render(graphics, 108, 25);
        GuiGameElement.of(EnchantmentPresses.PRESS.block().get().asItem()).scale(1.6).at(70, 16).render(graphics);
    }
}
