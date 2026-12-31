package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing;
import com.more_recipes.even_more_recipes.fluidindustry.plumbing.StrainingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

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
import com.more_recipes.even_more_recipes.fluidindustry.foundry.BronzeFoundry;
import com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI of the Fluid and Industry update: the Straining category and one info page per block. The numbers in the info text
 * ({@code createevenmorerecipes.info.plumbing.<id>}) are copied by hand from the block entity classes.
 */
public final class FluidIndustryJEI {

    private static final String KEY = "createevenmorerecipes.info.plumbing.";

    private FluidIndustryJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(StrainingCategory.create());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        info(registration, BronzePlumbing.RIVER_INTAKE.stack(), "river_intake");
        info(registration, BronzePlumbing.COMPRESSED_RIVER_INTAKE.stack(), "compressed_river_intake");
        info(registration, BronzePlumbing.STRAINER.stack(), "strainer");
        info(registration, BronzePlumbing.COMPRESSED_STRAINER.stack(), "compressed_strainer");
        info(registration, BronzePlumbing.FLOW_REGULATOR.stack(), "flow_regulator");
        info(registration, new ItemStack(BronzePlumbing.HAND_TRANSFER_PUMP_ITEM.get()), "hand_transfer_pump");
        info(registration, BronzePlumbing.SAFETY_SHOWER.stack(), "safety_shower");
        info(registration, BronzePlumbing.DRIP_FEEDER.stack(), "drip_feeder");
        info(registration, BronzeFoundry.TIDE_MILL.stack(), "tide_mill");
        info(registration, BronzeFoundry.BUCKET_DREDGE.stack(), "bucket_dredge");
        info(registration, BronzeFoundry.COMPRESSED_BUCKET_DREDGE.stack(), "compressed_bucket_dredge");
        info(registration, new ItemStack(BronzeFoundry.TUNED_ALARM_BELL_ITEM.get()), "tuned_alarm_bell");
        info(registration, HeatLoops.HEATER.stack(), "thermal_oil_heater");
        info(registration, HeatLoops.COMPRESSED_HEATER.stack(), "compressed_thermal_oil_heater");
        info(registration, HeatLoops.HEAT_JACKET.stack(), "heat_jacket");
        info(registration, HeatLoops.EXPANSION_TANK.stack(), "expansion_tank");
        info(registration, HeatLoops.HEAT_METER.stack(), "heat_meter");
        info(registration, HeatLoops.LAGGING.toStack(), "slag_wool_lagging");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }

    @ParametersAreNonnullByDefault
    public static class StrainingCategory extends CreateRecipeCategory<StrainingRecipe> {

        public StrainingCategory(Info<StrainingRecipe> info) {
            super(info);
        }

        static CreateRecipeCategory<StrainingRecipe> create() {
            return new CreateRecipeCategory.Builder<StrainingRecipe>(StrainingRecipe.class)
                .addTypedRecipes(BronzePlumbing.STRAINING)
                .catalyst(BronzePlumbing.STRAINER.block()::get)
                .catalyst(BronzePlumbing.COMPRESSED_STRAINER.block()::get)
                .itemIcon(BronzePlumbing.STRAINER.block().get())
                .emptyBackground(178, 70)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "straining"),
                    StrainingCategory::new);
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, StrainingRecipe recipe, IFocusGroup focuses) {
            addFluidSlot(builder, 6, 12, recipe.fluidInput());
            List<FluidStack> fluids = recipe.getFluidResults();
            if (!fluids.isEmpty())
                addFluidSlot(builder, 98, 12, fluids.get(0));
            List<ProcessingOutput> items = recipe.getRollableResults();
            for (int i = 0; i < items.size(); i++) {
                ProcessingOutput output = items.get(i);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 119 + i % 3 * 19, 12 + i / 3 * 19)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));
            }
        }

        @Override
        protected void draw(StrainingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX,
                            double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 52, 40);
            GuiGameElement.of(BronzePlumbing.STRAINER.item().get()).scale(1.6).at(45, 10).render(graphics);
            graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("createevenmorerecipes.recipe.straining.time", recipe.time() / 20f), 6, 58,
                0xFF808080, false);
        }
    }
}
