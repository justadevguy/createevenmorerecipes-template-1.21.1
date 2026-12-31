package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowing;
import com.more_recipes.even_more_recipes.quartz.growth.CrystalGrowingRecipe;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page for crystal growing: the seed items (identical entries merged into one counted slot) and the growth
 * solution on the left, an arrow under the Crystal Growth Chamber, the grown crystals on the right and Create's heat
 * bar at the bottom with the burner that gives the heat: a Blaze Burner for heated, an Extreme Blaze Burner and
 * "Requires Ultra heat" for {@code ultra} recipes. The three chambers are the catalysts.
 */
@ParametersAreNonnullByDefault
public class CrystalGrowingCategory extends CreateRecipeCategory<CrystalGrowingRecipe> {

    /** The purple of the Ultra flames, for the heat text. */
    private static final int ULTRA_COLOR = 0xB07CFF;

    public CrystalGrowingCategory(Info<CrystalGrowingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link QuartzJEI}. */
    public static CreateRecipeCategory<CrystalGrowingRecipe> create() {
        return new CreateRecipeCategory.Builder<CrystalGrowingRecipe>(CrystalGrowingRecipe.class)
            .addTypedRecipes(CrystalGrowing.TYPE)
            .catalyst(GrowthChambers.CHAMBER.block()::get)
            .catalyst(GrowthChambers.COMPRESSED_CHAMBER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.CRYSTAL_GROWTH_CHAMBER.block()::get)
            .catalyst(GrowthChambers.PARALLEL_CHAMBER.block()::get)
            .itemIcon(GrowthChambers.CHAMBER.block().get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "crystal_growing"),
                CrystalGrowingCategory::new);
    }

    /** The machines' info page. */
    public static void registerInfo(IRecipeRegistration registration) {
        Component text = Component.translatable("createevenmorerecipes.info.quartz.growth_chamber");
        registration.addItemStackInfo(GrowthChambers.CHAMBER.stack(), text);
        registration.addItemStackInfo(GrowthChambers.COMPRESSED_CHAMBER.stack(), text);
        registration.addItemStackInfo(GrowthChambers.PARALLEL_CHAMBER.stack(), text);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CrystalGrowingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 14 + i * 19, 31)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        addFluidSlot(builder, 14 + i * 19, 31, recipe.input());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + o * 19, 31)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStacks(recipe.ultra() ? java.util.List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(), com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack())
                    : java.util.List.of(AllBlocks.BLAZE_BURNER.asStack()));
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(CrystalGrowingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(GrowthChambers.CHAMBER.block().get().asItem())
            .scale(1.5)
            .at(78, 8)
            .render(graphics);

        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = recipe.ultra() ? Component.translatable("createevenmorerecipes.recipe.crystal_growing.ultra")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, recipe.ultra() ? ULTRA_COLOR : heat.getColor(), false);
    }
}
