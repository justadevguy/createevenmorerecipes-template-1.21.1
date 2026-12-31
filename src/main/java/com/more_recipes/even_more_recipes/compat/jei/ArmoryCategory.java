package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryKind;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

/** JEI page of one Armory machine: the item inputs (repeated entries merge into a count) and fluid on the left, the machine in the middle, the part on the right. */
@ParametersAreNonnullByDefault
public class ArmoryCategory extends CreateRecipeCategory<ArmoryRecipe> {

    private final ArmoryKind kind;

    public ArmoryCategory(Info<ArmoryRecipe> info, ArmoryKind kind) {
        super(info);
        this.kind = kind;
    }

    /** One category per kind, registered by {@link ArmoryJEI}. */
    public static CreateRecipeCategory<ArmoryRecipe> create(ArmoryKind kind) {
        return new CreateRecipeCategory.Builder<ArmoryRecipe>(ArmoryRecipe.class)
            .addTypedRecipes(Armory.recipeType(kind))
            .catalyst(Armory.machine(kind).block()::get)
            .catalyst(Armory.compressedMachine(kind).block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3b.armory(kind).block()::get)
            .itemIcon(Armory.machine(kind).block().get())
            .emptyBackground(200, 78)
            .build(WorkshopJEI.id(kind.recipeName), info -> new ArmoryCategory(info, kind));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ArmoryRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        int x = 8;
        // Merge consecutive equal ingredients into one slot with a count.
        for (int i = 0; i < ingredients.size(); ) {
            int n = 1;
            while (i + n < ingredients.size() && ingredients.get(i + n).equals(ingredients.get(i)))
                n++;
            int count = n;
            builder.addSlot(RecipeIngredientRole.INPUT, x, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(java.util.Arrays.stream(ingredients.get(i).getItems()).map(s -> s.copyWithCount(count)).toList());
            x += 19;
            i += n;
        }
        if (!recipe.getFluidIngredients().isEmpty())
            addFluidSlot(builder, x + 2, 30, recipe.getFluidIngredients().get(0));
        List<ProcessingOutput> outputs = recipe.getRollableResults();
        for (int i = 0; i < outputs.size(); i++) {
            ProcessingOutput output = outputs.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 168 + i * 19, 30)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(ArmoryRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 140, 33);
        GuiGameElement.of(Armory.machine(kind).block().get().asItem()).scale(1.6).at(104, 4).render(graphics);
        int seconds = Math.max(1, recipe.getProcessingDuration() / 20);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.armory.time", seconds),
            8, 62, 0x808080, false);
    }
}
