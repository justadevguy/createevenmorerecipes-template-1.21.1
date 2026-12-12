package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.industry3.frame.FrameMachine;
import com.more_recipes.even_more_recipes.industry3.frame.FrameRecipe;
import com.more_recipes.even_more_recipes.industry3.frame.Frames;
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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page for framework processing (Industry III): the same layout as the Crucible page, with the machine's
 * controller drawn over the arrow and the structure needs (weight, special segments) under the heat bar.
 */
@ParametersAreNonnullByDefault
public class FrameProcessingCategory extends CreateRecipeCategory<FrameRecipe> {

    public FrameProcessingCategory(Info<FrameRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<FrameRecipe> create() {
        CreateRecipeCategory.Builder<FrameRecipe> builder = new CreateRecipeCategory.Builder<>(FrameRecipe.class)
            .addTypedRecipes(Frames.PROCESSING)
            .catalyst(AllBlocks.BLAZE_BURNER::get);
        for (var controller : Frames.CONTROLLERS.values())
            builder = builder.catalyst(controller::get);
        return builder
            .itemIcon(Frames.CONTROLLER_ITEMS.get("coke_battery").get())
            .emptyBackground(178, 112)
            .build(WorkshopJEI.id("frame_processing"), FrameProcessingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, FrameRecipe recipe, IFocusGroup focuses) {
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
        List<FluidStack> fluids = recipe.getFluidResults();
        for (int f = 0; f < fluids.size(); f++)
            addFluidSlot(builder, 160, 17 + f * 19, fluids.get(f));

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(FrameRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 90, 33);
        FrameMachine machine = FrameMachine.byId(recipe.machine());
        if (machine != null)
            GuiGameElement.of(Frames.CONTROLLER_ITEMS.get(machine.id()).get()).scale(1.5).at(91, 4).render(graphics);
        var font = Minecraft.getInstance().font;
        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        graphics.drawString(font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 86, heat.getColor(), false);
        if (machine != null)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.frame.jei.machine", machine.name()), 4, 98, 0x888888, false);
        StringBuilder needs = new StringBuilder();
        if (recipe.minWeight() > 1)
            needs.append(Component.translatable("createevenmorerecipes.frame.jei.weight", recipe.minWeight()).getString());
        if (recipe.special() > 0)
            needs.append(needs.isEmpty() ? "" : ", ")
                .append(Component.translatable("createevenmorerecipes.frame.jei.special", recipe.special()).getString());
        if (!needs.isEmpty())
            graphics.drawString(font, needs.toString(), 90, 98, 0xC08040, false);
    }
}
