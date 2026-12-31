package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.view.RecipeViews;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** Draws every {@link RecipeViews.View}: a 3-wide input grid, the machine between two arrows, a 4-wide result grid. */
@ParametersAreNonnullByDefault
public class ViewCategory<R extends Recipe<?>> extends CreateRecipeCategory<R> {

    private static final int WIDTH = 200, HEIGHT = 104, OUTPUT_X = 122;

    private final RecipeViews.View<R> view;

    public ViewCategory(Info<R> info, RecipeViews.View<R> view) {
        super(info);
        this.view = view;
    }

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        for (RecipeViews.View<?> view : RecipeViews.all())
            categories.add(create(view));
    }

    private static <R extends Recipe<?>> CreateRecipeCategory<R> create(RecipeViews.View<R> view) {
        CreateRecipeCategory.Builder<R> builder = new CreateRecipeCategory.Builder<R>(view.recipeClass())
            .addTypedRecipes(view.type())
            .itemIcon(view.machines().get(0).get())
            .emptyBackground(WIDTH, HEIGHT);
        for (Supplier<?> machine : view.machines())
            builder.catalyst(() -> (net.minecraft.world.level.ItemLike) machine.get());
        return builder.build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, view.name()),
            info -> new ViewCategory<>(info, view));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, R recipe, IFocusGroup focuses) {
        RecipeViews.Contents contents = view.read(recipe);
        int cell = 0;
        for (List<ItemStack> stacks : contents.inputs()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 3 + (cell % 3) * 19, 3 + (cell / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            cell++;
        }
        for (SizedFluidIngredient fluid : contents.fluidInputs()) {
            addFluidSlot(builder, 3 + (cell % 3) * 19, 3 + (cell / 3) * 19, fluid);
            cell++;
        }
        int out = 0;
        for (ProcessingOutput output : contents.outputs()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X + (out % 4) * 19, 3 + (out / 4) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
            out++;
        }
        for (FluidStack fluid : contents.fluidOutputs()) {
            addFluidSlot(builder, OUTPUT_X + (out % 4) * 19, 3 + (out / 4) * 19, fluid);
            out++;
        }
        int x = 89 - (view.needed().size() - 1) * 9;
        for (RecipeViews.Needed<R> needed : view.needed()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, x, 3)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(needed.stacks().apply(recipe))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable(needed.tooltip())));
            x += 19;
        }
        HeatCondition heat = contents.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 81, 58).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 100, 58).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(R recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 60, 28);
        GuiGameElement.of(view.machines().get(0).get().asItem())
            .scale(1.6)
            .at(85, 24)
            .render(graphics);
        var font = Minecraft.getInstance().font;
        HeatCondition heat = view.read(recipe).heat();
        int y = 78;
        if (heat != HeatCondition.NONE) {
            graphics.drawCenteredString(font, CreateLang.translateDirect(heat.getTranslationKey()), WIDTH / 2, y, heat.getColor());
            y += 9;
        }
        if (view.timed() && recipe instanceof ProcessingRecipe<?, ?> processing && processing.getProcessingDuration() > 0) {
            graphics.drawCenteredString(font, Component.translatable("createevenmorerecipes.recipe_view.seconds",
                String.format("%.1f", processing.getProcessingDuration() / 20f)), WIDTH / 2, y, 0xA0A0A0);
            y += 9;
        }
        for (Function<R, Component> note : view.notes()) {
            Component text = note.apply(recipe);
            if (text == null)
                continue;
            graphics.drawCenteredString(font, text, WIDTH / 2, y, 0xA0A0A0);
            y += 9;
        }
    }
}
