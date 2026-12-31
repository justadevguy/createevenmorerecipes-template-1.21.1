package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy;
import com.more_recipes.even_more_recipes.homestead.dairy.SolarEvaporatingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

@ParametersAreNonnullByDefault
public class SolarEvaporatingCategory extends CreateRecipeCategory<SolarEvaporatingRecipe> {

    public SolarEvaporatingCategory(Info<SolarEvaporatingRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<SolarEvaporatingRecipe> create() {
        return new CreateRecipeCategory.Builder<SolarEvaporatingRecipe>(SolarEvaporatingRecipe.class)
            .addTypedRecipes(HomesteadDairy.SOLAR_EVAPORATING)
            .catalyst(HomesteadDairy.SOLAR_PAN::get)
            .catalyst(HomesteadDairy.COMPRESSED_SOLAR_PAN::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.SOLAR_PAN.block()::get)
            .itemIcon(HomesteadDairy.SOLAR_PAN.get())
            .emptyBackground(178, 72)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "solar_evaporating"), SolarEvaporatingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SolarEvaporatingRecipe recipe, IFocusGroup focuses) {
        if (!recipe.getFluidIngredients().isEmpty()) {
            addFluidSlot(builder, 20, 26, recipe.getFluidIngredients().get(0));
        }
        List<ProcessingOutput> results = recipe.getRollableResults();
        for (int i = 0; i < results.size(); i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 130 + i * 19, 26)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(results.get(i).getStack());
        }
    }

    @Override
    protected void draw(SolarEvaporatingRecipe recipe, IRecipeSlotsView view, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 68, 30);
        GuiGameElement.of(HomesteadDairy.SOLAR_PAN.get().defaultBlockState())
            .scale(20)
            .at(84, 16)
            .render(graphics);
    }
}
