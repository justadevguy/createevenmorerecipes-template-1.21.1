package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCastingRecipe;
import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.HeatCondition;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI page for sand casting: the molten metal and the item ingredients (identical entries merged into one counted slot,
 * the Casting Sand among them) on the left, an arrow under the Sand Caster, the parts on the right, and Create's heat
 * bar with a Blaze Burner and "Requires Heated" below (every recipe needs it). Also holds the Sand Caster's info page.
 */
@ParametersAreNonnullByDefault
public class SandCastingCategory extends CreateRecipeCategory<SandCastingRecipe> {

    public SandCastingCategory(Info<SandCastingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FabricationJEI}. */
    public static CreateRecipeCategory<SandCastingRecipe> create() {
        return new CreateRecipeCategory.Builder<SandCastingRecipe>(SandCastingRecipe.class)
            .addTypedRecipes(SandCasters.SAND_CASTING)
            .catalyst(SandCasters.SAND_CASTER.block()::get)
            .itemIcon(SandCasters.SAND_CASTER.block().get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "sand_casting"), SandCastingCategory::new);
    }

    /** The Sand Caster's info page ({@code createevenmorerecipes.info.fabrication.sand_caster}); numbers copied by hand from the code. */
    static void registerInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(SandCasters.SAND_CASTER.stack(),
            Component.translatable("createevenmorerecipes.info.fabrication.sand_caster"));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SandCastingRecipe recipe, IFocusGroup focuses) {
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients())
            addFluidSlot(builder, 14, 12, fluid);
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 14 + i * 19, 40)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 3) * 19, 12 + (o / 3) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
            .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
    }

    @Override
    protected void draw(SandCastingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(SandCasters.SAND_CASTER.block().get().asItem())
            .scale(1.5)
            .at(78, 8)
            .render(graphics);
        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("createevenmorerecipes.recipe.sand_casting.heat"),
            9, 86, HeatCondition.HEATED.getColor(), false);
    }
}
