package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblockRecipe;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockDef;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI category for Grand Multiblock processing recipes ({@code createevenmorerecipes:grand_multiblock}).
 * Shows the target controller, tier, dimensions, wall block, heat requirement, and item/fluid slots.
 */
@ParametersAreNonnullByDefault
public class GrandMultiblockCategory extends CreateRecipeCategory<GrandMultiblockRecipe> {

    public GrandMultiblockCategory(Info<GrandMultiblockRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<GrandMultiblockRecipe> create() {
        CreateRecipeCategory.Builder<GrandMultiblockRecipe> builder =
            new CreateRecipeCategory.Builder<>(GrandMultiblockRecipe.class)
                .addTypedRecipes(GrandMultiblocks.RECIPE_TYPE)
                .catalyst(AllBlocks.BLAZE_BURNER::get);
        for (var ctrl : GrandMultiblocks.CONTROLLERS.values())
            builder = builder.catalyst(ctrl::get);
        return builder
            .itemIcon(GrandMultiblocks.CONTROLLER_ITEMS.get(MultiblockDef.ROTARY_DRUM_KILN.id).get())
            .emptyBackground(178, 112)
            .build(WorkshopJEI.id("grand_multiblock"), GrandMultiblockCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, GrandMultiblockRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 19, 8 + (i / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<SizedFluidIngredient> fIns = recipe.fluidInputs();
        for (int f = 0; f < fIns.size(); f++)
            addFluidSlot(builder, 66, 17 + f * 19, fIns.get(f));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 2) * 19, 17 + (o / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        List<FluidStack> fOuts = recipe.getFluidResults();
        for (int f = 0; f < fOuts.size(); f++)
            addFluidSlot(builder, 160, (fOuts.size() > 2 ? 8 : 17) + f * 19, fOuts.get(f));

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(GrandMultiblockRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        MultiblockDef def = MultiblockDef.byId(recipe.machine());
        var font = Minecraft.getInstance().font;
        if (def != null) {
            GuiGameElement.of(GrandMultiblocks.CONTROLLER_ITEMS.get(def.id).get())
                .scale(1.5).at(91, 4).render(graphics);
            graphics.drawString(font,
                Component.literal(def.tier.displayName + " " + def.width + "x" + def.height + "x" + def.depth),
                4, 86, 0xFF404040, false);
            graphics.drawString(font,
                Component.literal("Wall: " + def.wallId + " (" + recipe.time() + "t)"),
                4, 98, 0xFF606060, false);
        }
        HeatCondition heat = recipe.heat();
        if (heat != HeatCondition.NONE) {
            graphics.drawString(font,
                Component.literal(heat == HeatCondition.SUPERHEATED ? "Superheated" : "Heated"),
                90, 72, heat == HeatCondition.SUPERHEATED ? 0xFF3377FF : 0xFFE86A17, false);
        }
    }
}
