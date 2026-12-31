package com.more_recipes.even_more_recipes.compat.jei.fluids;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzingRecipe;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/** JEI page for electrolyzing: the fluid and the Copper Electrode (worn, 1 damage per run) in, up to three fluids out. */
@ParametersAreNonnullByDefault
public class ElectrolyzingCategory extends CreateRecipeCategory<ElectrolyzingRecipe> {

    public ElectrolyzingCategory(Info<ElectrolyzingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link SteelAJEI}. */
    public static CreateRecipeCategory<ElectrolyzingRecipe> create() {
        return new CreateRecipeCategory.Builder<ElectrolyzingRecipe>(ElectrolyzingRecipe.class)
            .addTypedRecipes(Electrolyzers.ELECTROLYZING)
            .catalyst(Electrolyzers.ELECTROLYZER.block()::get)
            .catalyst(Electrolyzers.COMPRESSED_ELECTROLYZER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.ELECTROLYZER.block()::get)
            .itemIcon(Electrolyzers.ELECTROLYZER.block().get())
            .emptyBackground(178, 72)
            .build(SteelAJEI.id("electrolyzing"), ElectrolyzingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ElectrolyzingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 8, 30, recipe.getFluidIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.CATALYST, 33, 30)
            .setBackground(getRenderedSlot(), -1, -1)
            .addItemStacks(java.util.List.of(ExpansionItems.COPPER_ELECTRODE.toStack(),
                com.more_recipes.even_more_recipes.oilworks.decor.OilMaterials.GRAPHITE_ELECTRODE.toStack()))
            .addRichTooltipCallback((view, tooltip) -> {
                tooltip.add(Component.translatable("createevenmorerecipes.jei.electrolyzing.electrode")
                    .withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable("createevenmorerecipes.jei.electrolyzing.worn")
                    .withStyle(ChatFormatting.GRAY));
            });
        int x = 118;
        for (FluidStack fluid : recipe.getFluidResults()) {
            addFluidSlot(builder, x, 30, fluid);
            x += 19;
        }
    }

    @Override
    protected void draw(ElectrolyzingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 92, 33);
        GuiGameElement.of(Electrolyzers.ELECTROLYZER.block().get().asItem())
            .scale(1.6)
            .at(64, 6)
            .render(graphics);
    }
}
