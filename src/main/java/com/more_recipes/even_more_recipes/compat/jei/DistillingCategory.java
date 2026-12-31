package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.distillation.Distillation;
import com.more_recipes.even_more_recipes.industry.distillation.DistillingRecipe;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for distilling: the input fluid at the bottom left, an arrow into a drawn tower (base plus one segment per
 * level up to the tallest output), the fluid results in two columns of four (level 1 at the bottom of the first
 * column) each labelled with the level it condenses at ("Level 2+"), the item results on the right (labelled with
 * their level requirement when they have one), a line explaining reflux, and Create's heat bar at the bottom as on its
 * Mixer page. Ultra recipes show the Extreme Blaze Burner and "Requires Ultra heat" like the Autoclave's page.
 */
@ParametersAreNonnullByDefault
public class DistillingCategory extends CreateRecipeCategory<DistillingRecipe> {

    /** The purple of the Ultra flames, for the heat text. */
    private static final int ULTRA_COLOR = 0xB07CFF;
    /** The blue of the cold requirement text. */
    private static final int COLD_COLOR = 0x3A8FD6;
    /** The teal of the vacuum requirement text. */
    private static final int VACUUM_COLOR = 0x2A8C8C;
    private static final int WIDTH = 250;
    /** Top of the bottom row of outputs; each row up is {@link #ROW_STEP} higher. */
    private static final int BOTTOM_Y = 92;
    private static final int ROW_STEP = 22;
    private static final int ROWS = 4;
    private static final int COLUMN_X = 88;
    private static final int COLUMN_STEP = 62;
    private static final int ITEM_X = 214;
    private static final int ITEM_STEP = 30;
    private static final int HEAT_Y = 112;
    /** The Vacuum Segment slot (vacuum recipes), right of the heat slots. */
    private static final int VACUUM_X = 176;

    public DistillingCategory(Info<DistillingRecipe> info) {
        super(info);
    }

    /** The category; added by {@link CreateEvenMoreRecipesJEI}. */
    public static CreateRecipeCategory<DistillingRecipe> create() {
        return new CreateRecipeCategory.Builder<DistillingRecipe>(DistillingRecipe.class)
            .addTypedRecipes(Distillation.DISTILLING)
            .catalyst(Distillation.COLUMN::get)
            .catalyst(Distillation.SEGMENT::get)
            .catalyst(com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.COLUMN::get)
            .catalyst(com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.SEGMENT::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.COLD_PLATE::get)
            .catalyst(com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.SEGMENT::get)
            .catalyst(com.more_recipes.even_more_recipes.gasworks.Gasworks.BRONZE_BOOSTER::get)
            .itemIcon(Distillation.COLUMN.get())
            .emptyBackground(WIDTH, HEAT_Y + 23)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "distilling"), DistillingCategory::new);
    }

    private static int fluidX(int index) {
        return COLUMN_X + (index / ROWS) * COLUMN_STEP;
    }

    private static int fluidY(int index) {
        return BOTTOM_Y - (index % ROWS) * ROW_STEP;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, DistillingRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 4, BOTTOM_Y, recipe.input());

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int k = 0; k < fluids.size(); k++)
            addFluidSlot(builder, fluidX(k), fluidY(k), fluids.get(k));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int i = 0; i < items.size(); i++) {
            ProcessingOutput output = items.get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, ITEM_X, BOTTOM_Y - i * ITEM_STEP)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        if (recipe.isCold())
            builder.addSlot(RecipeIngredientRole.CATALYST, 134, HEAT_Y + 1)
                .addItemStack(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.COLD_PLATE_ITEM.toStack());
        if (recipe.vacuum())
            builder.addSlot(RecipeIngredientRole.CATALYST, VACUUM_X, HEAT_Y + 1)
                .addItemStack(com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums.SEGMENT_ITEM.toStack());
        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, HEAT_Y + 1)
                .addItemStacks(recipe.ultra() ? java.util.List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(), com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack())
                    : java.util.List.of(AllBlocks.BLAZE_BURNER.asStack()));
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, HEAT_Y + 1).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(DistillingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        graphics.drawWordWrap(font, Component.translatable("createevenmorerecipes.recipe.distilling.reflux"), 4, 0,
            WIDTH - 8, 0x404040);

        AllGuiTextures.JEI_ARROW.render(graphics, 23, BOTTOM_Y + 4);

        // The tower: the base under the arrow's end, one segment per level up to the tallest output.
        int levels = recipe.topLevel();
        for (int j = 0; j < recipe.getRollableResults().size(); j++)
            levels = Math.max(levels, recipe.itemLevelOf(j));
        int step = Math.min(14, 66 / Math.max(levels, 1));
        int x = 62;
        int baseY = BOTTOM_Y + 2;
        GuiGameElement.of(Distillation.COLUMN_ITEM.get()).at(x, baseY).render(graphics);
        for (int k = 1; k <= levels; k++)
            GuiGameElement.of(Distillation.SEGMENT_ITEM.get()).at(x, baseY - k * step).render(graphics);

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int k = 0; k < fluids.size(); k++)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.distilling.level", recipe.levelOf(k)),
                fluidX(k) + 22, fluidY(k) + 5, 0x404040, false);
        for (int j = 0; j < recipe.getRollableResults().size(); j++) {
            int itemLevel = recipe.itemLevelOf(j);
            if (itemLevel > 0)
                graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.distilling.level", itemLevel),
                    ITEM_X - 7, BOTTOM_Y - j * ITEM_STEP + 20, 0x404040, false);
        }

        if (recipe.vacuum())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.distilling.vacuum"),
                VACUUM_X + 20, HEAT_Y + 6, VACUUM_COLOR, false);
        if (recipe.pressure() != com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel.NONE)
            graphics.drawWordWrap(font, Component.translatable("createevenmorerecipes.recipe.pressure",
                Component.translatable("createevenmorerecipes.pressure." + recipe.pressure().key())), 4, 44, 54, 0x2A7FB0);
        HeatCondition heat = recipe.heat();
        (heat == HeatCondition.NONE ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, HEAT_Y);
        if (recipe.isCold()) {
            AllGuiTextures.JEI_NO_HEAT_BAR.render(graphics, 4, HEAT_Y);
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.distilling.cold",
                Component.translatable("createevenmorerecipes.cold." + recipe.cold().key())), 9, HEAT_Y + 6, COLD_COLOR, false);
            return;
        }
        Component text = recipe.ultra() ? Component.translatable("createevenmorerecipes.recipe.autoclaving.ultra")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(font, text, 9, HEAT_Y + 6, recipe.ultra() ? ULTRA_COLOR : heat.getColor(), false);
    }
}
