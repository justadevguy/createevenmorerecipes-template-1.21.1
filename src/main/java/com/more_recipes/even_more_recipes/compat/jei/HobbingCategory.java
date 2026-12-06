package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.fabrication.hobber.HobbingRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for hobbing: the item ingredients (repeated entries merged into a count) on the left, an arrow under the Gear
 * Hobber, the product on the right, and a catalyst slot that cycles through the four Hobs (any Hob works, it is not used
 * up: it loses 1 durability per run).
 */
@ParametersAreNonnullByDefault
public class HobbingCategory extends CreateRecipeCategory<HobbingRecipe> {

    public HobbingCategory(Info<HobbingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FabricationJEI}. */
    public static CreateRecipeCategory<HobbingRecipe> create() {
        return new CreateRecipeCategory.Builder<HobbingRecipe>(HobbingRecipe.class)
            .addTypedRecipes(GearHobbers.HOBBING)
            .catalyst(GearHobbers.HOBBER.block()::get)
            .itemIcon(GearHobbers.HOBBER.block().get())
            .emptyBackground(178, 100)
            .build(FabricationJEI.id("hobbing"), HobbingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, HobbingRecipe recipe, IFocusGroup focuses) {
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
        builder.addSlot(RecipeIngredientRole.CATALYST, 87, 56)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(List.of(GearHobbers.IRON_HOB.toStack(), GearHobbers.BRONZE_HOB.toStack(),
                GearHobbers.CAST_IRON_HOB.toStack(), GearHobbers.STEEL_HOB.toStack(), GearHobbers.BLAZESTEEL_HOB.toStack()))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("createevenmorerecipes.hobber.jei_hob")));
    }

    @Override
    protected void draw(HobbingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 34);
        GuiGameElement.of(GearHobbers.HOBBER.block().get().asItem())
            .scale(1.5)
            .at(98, 8)
            .render(graphics);
        int ticks = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 100;
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.hobber.jei_time", String.format("%.1f", ticks / 20f),
                String.format("%.1f", ticks / 40f)), 6, 84, 0x808080, false);
    }
}
