package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes;
import com.more_recipes.even_more_recipes.fluids.compressor.GasCompressingRecipe;
import com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors;
import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** JEI of the Gas stage F6a: the Gas Compressing category and info pages of the Air Intake, Compressor and Cylinders. */
public final class GasJEI {

    private static final String INFO = "createevenmorerecipes.info.fluids.";

    private GasJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(GasCompressingCategory.create());
    }

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(AirIntakes.INTAKE.stack(), Component.translatable(INFO + "air_intake"));
        registration.addItemStackInfo(GasCompressors.COMPRESSOR.stack(), Component.translatable(INFO + "gas_compressor"));
        registration.addItemStackInfo(List.of(new net.minecraft.world.item.ItemStack(GasCylinders.CYLINDER_ITEM.get()),
            new net.minecraft.world.item.ItemStack(GasCylinders.COMPRESSED_CYLINDER_ITEM.get())),
            Component.translatable(INFO + "gas_cylinder"));
    }

    @ParametersAreNonnullByDefault
    public static class GasCompressingCategory extends CreateRecipeCategory<GasCompressingRecipe> {

        public GasCompressingCategory(Info<GasCompressingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<GasCompressingRecipe> create() {
            return new CreateRecipeCategory.Builder<GasCompressingRecipe>(GasCompressingRecipe.class)
                .addTypedRecipes(GasCompressors.COMPRESSING)
                .catalyst(GasCompressors.COMPRESSOR.block()::get)
                .catalyst(GasCompressors.COMPRESSED_COMPRESSOR.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.GAS_COMPRESSOR.block()::get)
                .itemIcon(GasCompressors.COMPRESSOR.block().get())
                .emptyBackground(178, 60)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gas_compressing"),
                    GasCompressingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, GasCompressingRecipe recipe, IFocusGroup focuses) {
            addFluidSlot(builder, 8, 22, recipe.getFluidIngredients().get(0));
            recipe.getFluidResults().forEach(result -> addFluidSlot(builder, 150, 22, result));
            for (ProcessingOutput output : recipe.getRollableResults())
                builder.addSlot(RecipeIngredientRole.OUTPUT, 150, 22)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack());
        }

        @Override
        protected void draw(GasCompressingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 108, 25);
            GuiGameElement.of(GasCompressors.COMPRESSOR.item().get()).scale(1.4).at(60, 12).render(graphics);
        }
    }
}
