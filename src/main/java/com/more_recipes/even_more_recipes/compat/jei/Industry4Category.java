package com.more_recipes.even_more_recipes.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines8;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.industry4.Industry4Recipe;
import com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums;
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

/**
 * JEI page of one Industry IV machine: the item inputs (repeated entries merge into a count) and fluid on the left, the
 * machine in the middle, the results on the right; the heat bar for heated kinds, a Vacuum Pump slot for vacuum kinds.
 */
@ParametersAreNonnullByDefault
public class Industry4Category extends CreateRecipeCategory<Industry4Recipe> {

    private final Industry4Kind kind;

    public Industry4Category(Info<Industry4Recipe> info, Industry4Kind kind) {
        super(info);
        this.kind = kind;
    }

    /** One category per kind, registered by {@link Industry4JEI}. */
    public static CreateRecipeCategory<Industry4Recipe> create(Industry4Kind kind) {
        CreateRecipeCategory.Builder<Industry4Recipe> builder = new CreateRecipeCategory.Builder<Industry4Recipe>(Industry4Recipe.class)
            .addTypedRecipes(Industry4.recipeType(kind))
            .catalyst(Industry4.machine(kind).block()::get)
            .catalyst(Industry4.compressedMachine(kind).block()::get);
        if (SupercompressedMachines5c.FOUNDRY_KINDS.contains(kind))
            builder.catalyst(SupercompressedMachines5c.foundry(kind).block()::get);
        if (SupercompressedMachines8.STEEL_KINDS.contains(kind))
            builder.catalyst(SupercompressedMachines8.steel(kind).block()::get);
        return builder
            .itemIcon(Industry4.machine(kind).block().get())
            .emptyBackground(200, kind.heated || kind.needsCold() ? 102 : 78)
            .build(WorkshopJEI.id(kind.recipeName), info -> new Industry4Category(info, kind));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, Industry4Recipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        int x = 8;
        for (int i = 0; i < ingredients.size(); ) {
            int n = 1;
            while (i + n < ingredients.size() && ingredients.get(i + n).equals(ingredients.get(i)))
                n++;
            int count = n;
            builder.addSlot(RecipeIngredientRole.INPUT, x, 30)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(Arrays.stream(ingredients.get(i).getItems()).map(s -> s.copyWithCount(count)).toList());
            x += 19;
            i += n;
        }
        if (!recipe.getFluidIngredients().isEmpty())
            addFluidSlot(builder, x + 2, 30, recipe.getFluidIngredients().get(0));
        List<ProcessingOutput> outputs = recipe.getRollableResults();
        for (int i = 0; i < outputs.size(); i++) {
            ProcessingOutput output = outputs.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 162 + (i % 2) * 19, 21 + (i / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        if (kind.vacuum)
            builder.addSlot(RecipeIngredientRole.CATALYST, 82, 56)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(Vacuums.PUMP_ITEM.toStack());
        HeatCondition heat = recipe.getRequiredHeat();
        if (kind.heated && !heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (kind.heated && !heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(Industry4Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 118, 33);
        GuiGameElement.of(Industry4.machine(kind).block().get().asItem()).scale(1.6).at(92, 4).render(graphics);
        int seconds = Math.max(1, recipe.getProcessingDuration() / 20);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.industry4.time", seconds),
            8, 62, 0x808080, false);
        if (kind.needsCold()) {
            GuiGameElement.of(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.COLD_PLATE_ITEM.get()).at(4, 78).render(graphics);
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.jei.industry4.cold",
                Component.translatable("createevenmorerecipes.cold." + kind.cold.key())), 26, 84, 0x4F9FD0, false);
        }
        if (kind.heated) {
            HeatCondition heat = recipe.getRequiredHeat();
            (heat == HeatCondition.NONE ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
            graphics.drawString(Minecraft.getInstance().font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 86,
                heat.getColor(), false);
        }
    }
}
