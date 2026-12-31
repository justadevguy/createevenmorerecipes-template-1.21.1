package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.glassworks.GlassblowingRecipe;
import com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks;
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
 * JEI page for glassblowing: the item ingredients (identical entries merged into one counted slot) on the left, an
 * arrow under the Glassworks, up to two results on the right and Create's heat bar at the bottom with the heater that
 * gives the recipe's heat (as on its Mixer page).
 */
@ParametersAreNonnullByDefault
public class GlassblowingCategory extends CreateRecipeCategory<GlassblowingRecipe> {

    public GlassblowingCategory(Info<GlassblowingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FrontierJEI}. */
    public static CreateRecipeCategory<GlassblowingRecipe> create() {
        return new CreateRecipeCategory.Builder<GlassblowingRecipe>(GlassblowingRecipe.class)
            .addTypedRecipes(Glassworks.GLASSBLOWING)
            .catalyst(Glassworks.GLASSWORKS.block()::get)
            .catalyst(Glassworks.COMPRESSED_GLASSWORKS.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.GLASSWORKS.block()::get)
            .itemIcon(Glassworks.GLASSWORKS.block().get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "glassblowing"), GlassblowingCategory::new);
    }

    /** The machine's info page. */
    public static void registerInfo(IRecipeRegistration registration) {
        Component text = Component.translatable("createevenmorerecipes.info.frontier.glassworks");
        registration.addItemStackInfo(Glassworks.GLASSWORKS.stack(), text);
        registration.addItemStackInfo(Glassworks.COMPRESSED_GLASSWORKS.stack(), text);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, GlassblowingRecipe recipe, IFocusGroup focuses) {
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
        if (!recipe.getFluidIngredients().isEmpty())
            addFluidSlot(builder, 14 + i * 19, 31, recipe.getFluidIngredients().get(0));

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + o * 19, 31)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        HeatCondition heat = recipe.getRequiredHeat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(GlassblowingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(Glassworks.GLASSWORKS.block().get().asItem())
            .scale(1.5)
            .at(78, 8)
            .render(graphics);

        HeatCondition heat = recipe.getRequiredHeat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(Minecraft.getInstance().font, text, 9, 86, heat.getColor(), false);
    }
}
