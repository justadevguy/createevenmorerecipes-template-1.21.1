package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;
import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlates;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenchBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches;
import com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenchingRecipe;
import com.more_recipes.even_more_recipes.fluids.decor.SlagDecor;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherTiers;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchingRecipe;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors;
import com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractingRecipe;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectors;
import com.more_recipes.even_more_recipes.fluids.reformer.Reformers;
import com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines;
import com.more_recipes.even_more_recipes.fluids.utility.FluidUtilities;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

/** JEI categories, catalysts, and info pages for the Fluid Expansion Uses update. */
public final class FluidUsesJEI {

    private static final String INFO = "createevenmorerecipes.info.fluids_uses.";
    private static final RecipeType<ChemRecipe> REFORMING_TYPE =
        RecipeType.create(CreateEvenMoreRecipes.MODID, ChemRecipe.Kind.REFORMING.id, ChemRecipe.class);

    private FluidUsesJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(ChemCategory.create(ChemRecipe.Kind.REFORMING, Reformers.REFORMER.get()));
        categories.add(ProcessingFluidCategory.acidEtching());
        categories.add(ProcessingFluidCategory.cryoQuenching());
        categories.add(ProcessingFluidCategory.solventExtracting());
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(Reformers.COMPRESSED_ITEM.toStack(), REFORMING_TYPE);
        registration.addRecipeCatalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CATALYTIC_REFORMER.stack(), REFORMING_TYPE);
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Reformers.ITEM.toStack(), "catalytic_reformer");
        info(registration, Reformers.COMPRESSED_ITEM.toStack(), "catalytic_reformer");
        info(registration, GasTurbines.ITEM.toStack(), "gas_turbine");
        info(registration, GasTurbines.COMPRESSED_ITEM.toStack(), "gas_turbine");
        info(registration, OxygenInjectors.ITEM.toStack(), "oxygen_injector");
        info(registration, LiquidSprayers.ITEM.toStack(), "liquid_sprayer");
        info(registration, ConcreteWorks.MIXER.stack(), "concrete_mixer_contraption");
        info(registration, AcidEtchers.ITEM.toStack(), "acid_etcher");
        info(registration, AcidEtchers.COMPRESSED_ITEM.toStack(), "acid_etcher");
        info(registration, AcidEtcherTiers.PARALLEL.item().toStack(), "acid_etcher");
        info(registration, AcidEtcherTiers.ROUTED.item().toStack(), "acid_etcher");
        info(registration, CryoQuenches.CHAMBER.stack(), "cryo_quench_chamber");
        info(registration, CryoQuenches.COMPRESSED_CHAMBER.stack(), "cryo_quench_chamber");
        info(registration, SolventExtractors.EXTRACTOR.stack(), "solvent_extractor");
        info(registration, SolventExtractors.COMPRESSED_EXTRACTOR.stack(), "solvent_extractor");
        info(registration, SolventExtractorTiers.PARALLEL.item().toStack(), "solvent_extractor");
        info(registration, SolventExtractorTiers.ROUTED.item().toStack(), "solvent_extractor");
        info(registration, FluidUtilities.DISCHARGE_LAMP_ITEM.toStack(), "discharge_lamp");
        info(registration, FluidUtilities.GREENHOUSE_DIFFUSER_ITEM.toStack(), "greenhouse_diffuser");
        info(registration, FluidUtilities.CRYO_DIFFUSER_ITEM.toStack(), "cryo_diffuser");
        info(registration, SlagDecor.SLAG_GLASS.toStack(), "slag_glass");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(INFO + id));
    }

    @ParametersAreNonnullByDefault
    public static final class ProcessingFluidCategory<R extends StandardProcessingRecipe<?>> extends CreateRecipeCategory<R> {

        private final ItemLike icon;
        private final int defaultTime;
        private final boolean workshopScale;

        private ProcessingFluidCategory(Info<R> info, ItemLike icon, int defaultTime, boolean workshopScale) {
            super(info);
            this.icon = icon;
            this.defaultTime = defaultTime;
            this.workshopScale = workshopScale;
        }

        static CreateRecipeCategory<AcidEtchingRecipe> acidEtching() {
            return new CreateRecipeCategory.Builder<AcidEtchingRecipe>(AcidEtchingRecipe.class)
                .addTypedRecipes(AcidEtchers.ACID_ETCHING)
                .catalyst(AcidEtchers.ACID_ETCHER::get)
                .catalyst(AcidEtchers.COMPRESSED_ACID_ETCHER::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.ACID_ETCHER.block()::get)
                .catalyst(AcidEtcherTiers.PARALLEL.master()::get)
                .catalyst(AcidEtcherTiers.ROUTED.master()::get)
                .itemIcon(AcidEtchers.ACID_ETCHER.get())
                .emptyBackground(178, 86)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "acid_etching"),
                    info -> new ProcessingFluidCategory<>(info, AcidEtchers.ACID_ETCHER.get(), AcidEtchingRecipe.DEFAULT_TIME, false));
        }

        static CreateRecipeCategory<CryoQuenchingRecipe> cryoQuenching() {
            return new CreateRecipeCategory.Builder<CryoQuenchingRecipe>(CryoQuenchingRecipe.class)
                .addTypedRecipes(CryoQuenches.CRYO_QUENCHING)
                .catalyst(CryoQuenches.CHAMBER.block()::get)
                .catalyst(CryoQuenches.COMPRESSED_CHAMBER.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.CRYO_QUENCH_CHAMBER.block()::get)
                .catalyst(ColdPlates.COLD_PLATE::get)
                .itemIcon(CryoQuenches.CHAMBER.block().get())
                .emptyBackground(178, 86)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cryo_quenching"),
                    info -> new ProcessingFluidCategory<>(info, CryoQuenches.CHAMBER.block().get(), 60, true));
        }

        static CreateRecipeCategory<SolventExtractingRecipe> solventExtracting() {
            return new CreateRecipeCategory.Builder<SolventExtractingRecipe>(SolventExtractingRecipe.class)
                .addTypedRecipes(SolventExtractors.SOLVENT_EXTRACTING)
                .catalyst(SolventExtractors.EXTRACTOR.block()::get)
                .catalyst(SolventExtractors.COMPRESSED_EXTRACTOR.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SOLVENT_EXTRACTOR.block()::get)
                .catalyst(SolventExtractorTiers.PARALLEL.master()::get)
                .catalyst(SolventExtractorTiers.ROUTED.master()::get)
                .itemIcon(SolventExtractors.EXTRACTOR.block().get())
                .emptyBackground(178, 86)
                .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "solvent_extracting"),
                    info -> new ProcessingFluidCategory<>(info, SolventExtractors.EXTRACTOR.block().get(), 100, true));
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, R recipe, IFocusGroup focuses) {
            List<Ingredient> ings = recipe.getIngredients();
            for (int i = 0; i < ings.size() && i < 4; i++) {
                builder.addSlot(RecipeIngredientRole.INPUT, 6 + (i % 2) * 19, 10 + (i / 2) * 19)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addIngredients(ings.get(i));
            }
            if (!recipe.getFluidIngredients().isEmpty())
                addFluidSlot(builder, 44, 10, recipe.getFluidIngredients().get(0));

            List<ProcessingOutput> items = recipe.getRollableResults();
            for (int i = 0; i < items.size() && i < 4; i++) {
                ProcessingOutput out = items.get(i);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 120 + (i % 2) * 19, 10 + (i / 2) * 19)
                    .setBackground(getRenderedSlot(out), -1, -1)
                    .addItemStack(out.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(out));
            }
            List<FluidStack> fluids = recipe.getFluidResults();
            for (int f = 0; f < fluids.size() && f < 2; f++)
                addFluidSlot(builder, 120 + f * 19, 48, fluids.get(f));
        }

        @Override
        protected void draw(R recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 74, 24);
            GuiGameElement.of(new ItemStack(icon)).scale(1.5).at(72, 34).render(graphics);
            int time = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : defaultTime;
            String secs = String.format(Locale.ROOT, "%.1f", (workshopScale ? time / 4f : time) / 20f);
            String key = workshopScale ? "createevenmorerecipes.recipe.fluids_uses.time_64"
                : "createevenmorerecipes.recipe.fluids_uses.time";
            graphics.drawString(Minecraft.getInstance().font, Component.translatable(key, secs), 6, 72, 0xFF808080, false);
        }
    }
}
