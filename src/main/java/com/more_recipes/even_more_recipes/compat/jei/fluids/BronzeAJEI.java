package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporatingRecipe;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentingRecipe;
import com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes;
import com.more_recipes.even_more_recipes.fluids.tap.TreeTapRecipe;
import com.more_recipes.even_more_recipes.fluids.tap.TreeTaps;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI pages of Fluid Expansion stage F3a: the Tree Tapping, Fermenting and Evaporating categories and an info page per
 * machine. Called from {@code FluidExpansionJEI}.
 */
public final class BronzeAJEI {

    private static final String INFO = "createevenmorerecipes.info.fluids.";

    private BronzeAJEI() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(new CreateRecipeCategory.Builder<TreeTapRecipe>(TreeTapRecipe.class)
            .addTypedRecipes(TreeTaps.TREE_TAPPING)
            .catalyst(TreeTaps.TAP.block()::get)
            .itemIcon(TreeTaps.TAP.block().get())
            .emptyBackground(130, 50)
            .build(id("tree_tapping"), TreeTappingCategory::new));
        categories.add(new CreateRecipeCategory.Builder<FermentingRecipe>(FermentingRecipe.class)
            .addTypedRecipes(FermentationVats.FERMENTING)
            .catalyst(FermentationVats.VAT.block()::get)
            .catalyst(FermentationVats.COMPRESSED_VAT.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.FERMENTATION_VAT.block()::get)
            .itemIcon(FermentationVats.VAT.block().get())
            .emptyBackground(178, 90)
            .build(id("fermenting"), FermentingCategory::new));
        categories.add(new CreateRecipeCategory.Builder<EvaporatingRecipe>(EvaporatingRecipe.class)
            .addTypedRecipes(EvaporationPans.EVAPORATING)
            .catalyst(EvaporationPans.PAN.block()::get)
            .itemIcon(EvaporationPans.PAN.block().get())
            .emptyBackground(178, 70)
            .build(id("evaporating"), EvaporatingCategory::new));
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(TreeTaps.TAP.stack(), Component.translatable(INFO + "tree_tap"));
        registration.addItemStackInfo(FermentationVats.VAT.stack(), Component.translatable(INFO + "fermentation_vat"));
        registration.addItemStackInfo(EvaporationPans.PAN.stack(), Component.translatable(INFO + "evaporation_pan"));
        registration.addItemStackInfo(SeawaterIntakes.INTAKE.stack(), Component.translatable(INFO + "seawater_intake"));
        registration.addIngredientInfo(new ItemStack(com.more_recipes.even_more_recipes.fluids.ExpansionItems.SALT_CRUST.get()),
            VanillaTypes.ITEM_STACK, Component.translatable(INFO + "salt_crust"));
    }

    // ---- Tree tapping ---------------------------------------------------------------------------------------------

    /** A log (or the logs of a tag) on the left, the Tap, the fluid on the right. */
    @ParametersAreNonnullByDefault
    static class TreeTappingCategory extends CreateRecipeCategory<TreeTapRecipe> {

        TreeTappingCategory(Info<TreeTapRecipe> info) {
            super(info);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, TreeTapRecipe recipe, IFocusGroup focuses) {
            List<ItemStack> logs = new ArrayList<>();
            recipe.log().forEach(holder -> {
                ItemStack stack = new ItemStack(holder.value());
                if (!stack.isEmpty())
                    logs.add(stack);
            });
            builder.addSlot(RecipeIngredientRole.INPUT, 12, 16).setBackground(getRenderedSlot(), -1, -1).addItemStacks(logs);
            addFluidSlot(builder, 100, 16, recipe.result());
        }

        @Override
        protected void draw(TreeTapRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX,
                            double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 34, 19);
            GuiGameElement.of(TreeTaps.TAP.item().get()).scale(1.2).at(54, 14).render(graphics);
            AllGuiTextures.JEI_ARROW.render(graphics, 76, 19);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.jei.tree_tapping.rate", recipe.result().getAmount()),
                12, 38, 0x808080, false);
        }
    }

    // ---- Fermenting -----------------------------------------------------------------------------------------------

    /** Items and fluids on the left, the Vat, fluids and items on the right, the time under it. */
    @ParametersAreNonnullByDefault
    static class FermentingCategory extends CreateRecipeCategory<FermentingRecipe> {

        FermentingCategory(Info<FermentingRecipe> info) {
            super(info);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, FermentingRecipe recipe, IFocusGroup focuses) {
            List<Ingredient> items = recipe.getIngredients();
            for (int i = 0; i < items.size(); i++)
                builder.addSlot(RecipeIngredientRole.INPUT, 6 + (i % 2) * 19, 10 + (i / 2) * 19)
                    .setBackground(getRenderedSlot(), -1, -1).addIngredients(items.get(i));
            for (int f = 0; f < recipe.fluidInputs().size(); f++)
                addFluidSlot(builder, 6 + f * 19, 52, recipe.fluidInputs().get(f));

            List<FluidStack> fluids = recipe.getFluidResults();
            for (int f = 0; f < fluids.size(); f++)
                addFluidSlot(builder, 118, 16 + f * 19, fluids.get(f));
            List<ProcessingOutput> results = recipe.getRollableResults();
            for (int o = 0; o < results.size(); o++) {
                ProcessingOutput output = results.get(o);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 148, 16 + o * 19)
                    .setBackground(getRenderedSlot(output), -1, -1).addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));
            }
        }

        @Override
        protected void draw(FermentingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX,
                            double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 48, 30);
            GuiGameElement.of(FermentationVats.VAT.item().get()).scale(1.6).at(70, 12).render(graphics);
            AllGuiTextures.JEI_ARROW.render(graphics, 92, 30);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.jei.fermenting.time", recipe.time() / 20),
                70, 62, 0x808080, false);
        }
    }

    // ---- Evaporating ----------------------------------------------------------------------------------------------

    /** The fluid on the left, the Pan, the salt (and syrup) on the right, the sun requirement under it. */
    @ParametersAreNonnullByDefault
    static class EvaporatingCategory extends CreateRecipeCategory<EvaporatingRecipe> {

        EvaporatingCategory(Info<EvaporatingRecipe> info) {
            super(info);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, EvaporatingRecipe recipe, IFocusGroup focuses) {
            addFluidSlot(builder, 14, 16, recipe.fluidInput());
            int x = 118;
            for (FluidStack fluid : recipe.getFluidResults()) {
                addFluidSlot(builder, x, 16, fluid);
                x += 24;
            }
            List<ProcessingOutput> results = recipe.getRollableResults();
            for (int o = 0; o < results.size(); o++) {
                ProcessingOutput output = results.get(o);
                builder.addSlot(RecipeIngredientRole.OUTPUT, x + o * 19, 16)
                    .setBackground(getRenderedSlot(output), -1, -1).addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));
            }
        }

        @Override
        protected void draw(EvaporatingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX,
                            double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 38, 19);
            GuiGameElement.of(EvaporationPans.PAN.item().get()).scale(1.6).at(60, 10).render(graphics);
            AllGuiTextures.JEI_ARROW.render(graphics, 92, 19);
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.evaporating.time", recipe.time() / 20),
                14, 42, 0x808080, false);
            graphics.drawString(font, Component.translatable("createevenmorerecipes.jei.evaporating.sky"), 14, 54, 0x808080, false);
        }
    }
}
