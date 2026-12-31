package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingParams;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI page for sifting: the material, the fluid of a wet recipe (if any) and the mesh on the left, an arrow over the
 * Kinetic Sifter, the results (with their chances) in a grid on the right, then the tag results (every item of the tag
 * in one cycling slot, only for tags that have items). One page per material and mesh: better meshes are faster and
 * luckier. The grid has 6 columns and room for 24 outputs.
 */
@ParametersAreNonnullByDefault
public class SiftingCategory extends CreateRecipeCategory<SiftingRecipe> {

    private static final int COLUMNS = 6;

    public SiftingCategory(Info<SiftingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<SiftingRecipe> create() {
        return new CreateRecipeCategory.Builder<SiftingRecipe>(SiftingRecipe.class)
            .addTypedRecipes(Sifters.SIFTING)
            .catalyst(Sifters.SIFTER.block()::get)
            .catalyst(Sifters.COMPRESSED_SIFTER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.workshop.screening.Screening.DECK_SIFTER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.workshop.screening.Screening.COMPRESSED_DECK_SIFTER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SIFTER.block()::get)
            .itemIcon(Sifters.SIFTER.block().get())
            .emptyBackground(204, 96)
            .build(WorkshopJEI.id("sifting"), SiftingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SiftingRecipe recipe, IFocusGroup focuses) {
        boolean wet = recipe.isWet();
        builder.addSlot(RecipeIngredientRole.INPUT, 6, wet ? 12 : 18)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.material());
        if (wet)
            addFluidSlot(builder, 6, 33, recipe.getFluidIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.CATALYST, 6, 54)
            .setBackground(getRenderedSlot(), -1, -1)
            .addIngredients(recipe.mesh())
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("createevenmorerecipes.sifter.jei_mesh")));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 88 + (i % COLUMNS) * 19, 8 + (i / COLUMNS) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        int slot = items.size();
        for (SiftingParams.TagResult tagResult : recipe.tagResults()) {
            List<ItemStack> stacks = SiftingRecipe.tagItems(tagResult.tag()).stream()
                .map(item -> new ItemStack(item, tagResult.count())).toList();
            if (stacks.isEmpty())
                continue;
            float chance = tagResult.chance();
            builder.addSlot(RecipeIngredientRole.OUTPUT, 88 + (slot % COLUMNS) * 19, 8 + (slot / COLUMNS) * 19)
                .setBackground(getRenderedSlot(chance), -1, -1)
                .addItemStacks(stacks)
                .addRichTooltipCallback((view, tooltip) -> {
                    if (chance != 1)
                        tooltip.add(CreateLang.translateDirect("recipe.processing.chance",
                            chance < 0.01 ? "<1" : (int) (chance * 100)).withStyle(ChatFormatting.GOLD));
                    tooltip.add(Component.translatable("createevenmorerecipes.sifter.jei_tag",
                        "#" + tagResult.tag().location()).withStyle(ChatFormatting.GRAY));
                });
            slot++;
        }
    }

    @Override
    protected void draw(SiftingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 56, 40);
        GuiGameElement.of(Sifters.SIFTER.block().get().asItem())
            .scale(1.6)
            .at(28, 34)
            .render(graphics);
        int ticks = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 100;
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.sifter.jei_time", String.format("%.1f", ticks / 20f)),
            6, 84, 0x808080, false);
    }
}
