package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.blender.Blender;
import com.more_recipes.even_more_recipes.fluids.blender.BlendingRecipe;
import com.more_recipes.even_more_recipes.fluids.dip.DippingRecipe;
import com.more_recipes.even_more_recipes.fluids.dip.Dips;
import com.more_recipes.even_more_recipes.fluids.settling.Settling;
import com.more_recipes.even_more_recipes.fluids.settling.SettlingRecipe;
import com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers;
import com.more_recipes.even_more_recipes.fluids.vulcanizer.VulcanizingRecipe;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangers;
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
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI of the Fluid Expansion's Bronze machines B5-B8 (F3b): the Settling, Blending, Dipping and Vulcanizing
 * categories and an info page per machine. Hooked from {@code FluidExpansionJEI}.
 */
public final class BronzeBJEI {

    private static final String INFO = "createevenmorerecipes.info.fluids.";

    private BronzeBJEI() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(SettlingCategory.create());
        categories.add(BlendingCategory.create());
        categories.add(DippingCategory.create());
        categories.add(VulcanizingCategory.create());
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(Settling.TANK.stack(), Component.translatable(INFO + "settling_tank"));
        registration.addItemStackInfo(Blender.MIXER.stack(), Component.translatable(INFO + "inline_fluid_mixer"));
        registration.addItemStackInfo(Dips.TANK.stack(), Component.translatable(INFO + "dip_tank"));
        registration.addItemStackInfo(Vulcanizers.VULCANIZER.stack(), Component.translatable(INFO + "vulcanizer"));
    }

    /** Ingredient entries with repeated ones merged into a count, in recipe order. */
    private static Map<Ingredient, Integer> merged(List<Ingredient> ingredients) {
        Map<String, Ingredient> byKey = new LinkedHashMap<>();
        Map<Ingredient, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            String key = Arrays.stream(ingredient.getItems())
                .map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()) + s.getComponentsPatch().toString())
                .sorted()
                .collect(Collectors.joining(","));
            Ingredient first = byKey.computeIfAbsent(key, k -> ingredient);
            counts.merge(first, 1, Integer::sum);
        }
        return counts;
    }

    // ---- Settling -----------------------------------------------------------------------------------------------

    @ParametersAreNonnullByDefault
    public static class SettlingCategory extends CreateRecipeCategory<SettlingRecipe> {

        public SettlingCategory(Info<SettlingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<SettlingRecipe> create() {
            return new CreateRecipeCategory.Builder<SettlingRecipe>(SettlingRecipe.class)
                .addTypedRecipes(Settling.SETTLING)
                .catalyst(Settling.TANK.block()::get)
                .itemIcon(Settling.TANK.block().get())
                .emptyBackground(178, 70)
                .build(id("settling"), SettlingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, SettlingRecipe recipe, IFocusGroup focuses) {
            addFluidSlot(builder, 8, 12, recipe.fluidInput());
            List<FluidStack> fluids = recipe.getFluidResults();
            for (int i = 0; i < fluids.size(); i++)
                addFluidSlot(builder, 121 + i * 19, 12, fluids.get(i));
            List<ProcessingOutput> items = recipe.getRollableResults();
            for (int i = 0; i < items.size(); i++) {
                ProcessingOutput output = items.get(i);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 155, 12)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack());
            }
        }

        @Override
        protected void draw(SettlingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 90, 15);
            GuiGameElement.of(Settling.TANK.item().get()).scale(1.5).at(58, 28).render(graphics);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.recipe.settling.time", recipe.time() / 20f), 8, 56, 0xFF808080,
                false);
        }
    }

    // ---- Blending -----------------------------------------------------------------------------------------------

    @ParametersAreNonnullByDefault
    public static class BlendingCategory extends CreateRecipeCategory<BlendingRecipe> {

        public BlendingCategory(Info<BlendingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<BlendingRecipe> create() {
            return new CreateRecipeCategory.Builder<BlendingRecipe>(BlendingRecipe.class)
                .addTypedRecipes(Blender.BLENDING)
                .catalyst(Blender.MIXER.block()::get)
                .itemIcon(Blender.MIXER.block().get())
                .emptyBackground(178, 60)
                .build(id("blending"), BlendingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, BlendingRecipe recipe, IFocusGroup focuses) {
            addFluidSlot(builder, 8, 8, recipe.first());
            addFluidSlot(builder, 8, 30, recipe.second());
            addFluidSlot(builder, 150, 19, recipe.result());
        }

        @Override
        protected void draw(BlendingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 100, 22);
            GuiGameElement.of(Blender.MIXER.item().get()).scale(1.6).at(55, 12).render(graphics);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.recipe.blending.rate", 100), 30, 48, 0xFF808080, false);
        }
    }

    // ---- Dipping ------------------------------------------------------------------------------------------------

    @ParametersAreNonnullByDefault
    public static class DippingCategory extends CreateRecipeCategory<DippingRecipe> {

        public DippingCategory(Info<DippingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<DippingRecipe> create() {
            return new CreateRecipeCategory.Builder<DippingRecipe>(DippingRecipe.class)
                .addTypedRecipes(Dips.DIPPING)
                .catalyst(Dips.TANK.block()::get)
                .catalyst(Dips.COMPRESSED_TANK.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.DIP_TANK.block()::get)
                .itemIcon(Dips.TANK.block().get())
                .emptyBackground(178, 70)
                .build(id("dipping"), DippingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, DippingRecipe recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 14, 12)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.getIngredients().get(0));
            addFluidSlot(builder, 34, 12, recipe.fluidInput());
            ProcessingOutput output = recipe.getRollableResults().get(0);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 12)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack());
        }

        @Override
        protected void draw(DippingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 90, 15);
            GuiGameElement.of(Dips.TANK.item().get()).scale(1.5).at(58, 28).render(graphics);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.recipe.dipping.time", recipe.time() / 20f), 14, 56, 0xFF808080,
                false);
        }
    }

    // ---- Vulcanizing --------------------------------------------------------------------------------------------

    @ParametersAreNonnullByDefault
    public static class VulcanizingCategory extends CreateRecipeCategory<VulcanizingRecipe> {

        public VulcanizingCategory(Info<VulcanizingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<VulcanizingRecipe> create() {
            return new CreateRecipeCategory.Builder<VulcanizingRecipe>(VulcanizingRecipe.class)
                .addTypedRecipes(Vulcanizers.VULCANIZING)
                .catalyst(Vulcanizers.VULCANIZER.block()::get)
                .catalyst(AllBlocks.BLAZE_BURNER::get)
                .catalyst(HeatExchangers.HEAT_EXCHANGER::get)
                .itemIcon(Vulcanizers.VULCANIZER.block().get())
                .emptyBackground(178, 100)
                .build(id("vulcanizing"), VulcanizingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, VulcanizingRecipe recipe, IFocusGroup focuses) {
            int i = 0;
            for (Map.Entry<Ingredient, Integer> entry : merged(recipe.getIngredients()).entrySet()) {
                List<ItemStack> stacks = new ArrayList<>();
                for (ItemStack stack : entry.getKey().getItems())
                    stacks.add(stack.copyWithCount(entry.getValue()));
                builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 19, 8 + (i / 3) * 19)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addItemStacks(stacks);
                i++;
            }
            if (recipe.hasFluidInput())
                addFluidSlot(builder, 66, 27, recipe.fluidInput());
            List<ProcessingOutput> items = recipe.getRollableResults();
            for (int o = 0; o < items.size(); o++) {
                ProcessingOutput output = items.get(o);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 2) * 19, 17 + (o / 2) * 19)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));
            }
            HeatCondition heat = recipe.heat();
            if (!heat.testBlazeBurner(HeatLevel.NONE))
                builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 77)
                    .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
            if (!heat.testBlazeBurner(HeatLevel.KINDLED))
                builder.addSlot(RecipeIngredientRole.CATALYST, 153, 77)
                    .addItemStack(AllItems.BLAZE_CAKE.asStack());
        }

        @Override
        protected void draw(VulcanizingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
            GuiGameElement.of(Vulcanizers.VULCANIZER.item().get()).scale(1.5).at(91, 4).render(graphics);
            HeatCondition heat = recipe.heat();
            boolean noHeat = heat == HeatCondition.NONE;
            (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 76);
            graphics.drawString(Minecraft.getInstance().font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 82,
                heat.getColor(), false);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.recipe.vulcanizing.time", recipe.time() / 20f), 90, 60,
                0xFF808080, false);
        }
    }
}
