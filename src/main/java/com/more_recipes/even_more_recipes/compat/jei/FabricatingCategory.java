package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.fabricator.FabricatingRecipe;
import com.more_recipes.even_more_recipes.industry.fabricator.Fabricators;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for fabricating: the item ingredients (identical entries merged into one counted slot, 3 per row) and the
 * fluid on the left, an arrow under the Mechanism Fabricator, the result on the right.
 */
@ParametersAreNonnullByDefault
public class FabricatingCategory extends CreateRecipeCategory<FabricatingRecipe> {

    public FabricatingCategory(Info<FabricatingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link ForgeJEI}. */
    public static CreateRecipeCategory<FabricatingRecipe> create() {
        return new CreateRecipeCategory.Builder<FabricatingRecipe>(FabricatingRecipe.class)
            .addTypedRecipes(Fabricators.FABRICATING)
            .catalyst(Fabricators.FABRICATOR.block()::get)
            .itemIcon(Fabricators.FABRICATOR.block().get())
            .emptyBackground(178, 78)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fabricating"), FabricatingCategory::new);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, FabricatingRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 19, 4 + (i / 3) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients())
            addFluidSlot(builder, 4 + 3 * 19, 4 + 19, fluid);

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 145 + (o % 2) * 19, 31 + (o / 2) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(FabricatingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 112, 34);
        GuiGameElement.of(Fabricators.FABRICATOR.block().get().asItem())
            .scale(1.5)
            .at(111, 2)
            .render(graphics);
    }
}
