package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers;
import com.more_recipes.even_more_recipes.fluids2.foam.Foam;
import com.more_recipes.even_more_recipes.fluids2.layup.Layup;
import com.more_recipes.even_more_recipes.fluids2.molder.Molding;
import com.more_recipes.even_more_recipes.fluids2.molder.MoldingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * JEI of Fluid Expansion II stage X2: the Injection Molding and Layup categories (fluids and items in, items out, moulds
 * shown as catalysts), the info pages of the Molders, Layup Table, Foam Sprayer, Foam Insulation and the Liquid Sprayer's
 * new modes. Hooked from {@code FluidExpansion2JEI}. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
@ParametersAreNonnullByDefault
public final class PolymersJEI {

    private PolymersJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(MoldingCategory.molding());
        categories.add(MoldingCategory.layup());
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Molding.MOLDER_ITEM.toStack(), "injection_molder");
        info(registration, Molding.COMPRESSED_MOLDER_ITEM.toStack(), "compressed_injection_molder");
        info(registration, Molding.PARALLEL.item().toStack(), "parallel_injection_molder");
        info(registration, Molding.ROUTED.item().toStack(), "routed_injection_molder");
        info(registration, Layup.TABLE_ITEM.toStack(), "fiberglass_layup_table");
        info(registration, Foam.SPRAYER_ITEM.toStack(), "foam_sprayer");
        info(registration, Foam.FOAM_INSULATION_ITEM.toStack(), "foam_insulation");
        info(registration, LiquidSprayers.ITEM.toStack(), "sprayer_modes");
    }

    /** No extra catalysts (the categories declare theirs); the hook is kept for symmetry with the other stages. */
    public static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }

    /** Shared page of molding and layup: up to 2 fluids and 4 items in, an arrow, up to 2 item stacks out. */
    public static class MoldingCategory extends CreateRecipeCategory<MoldingRecipe> {

        private final Supplier<? extends Item> machine;

        public MoldingCategory(Info<MoldingRecipe> info, Supplier<? extends Item> machine) {
            super(info);
            this.machine = machine;
        }

        static CreateRecipeCategory<MoldingRecipe> molding() {
            return new CreateRecipeCategory.Builder<MoldingRecipe>(MoldingRecipe.class)
                .addTypedRecipes(Molding.MOLDING)
                .catalyst(Molding.MOLDER::get)
                .catalyst(Molding.COMPRESSED_MOLDER::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.INJECTION_MOLDER.block()::get)
                .catalyst(() -> Molding.PARALLEL.master().get())
                .catalyst(() -> Molding.ROUTED.master().get())
                .itemIcon(Molding.MOLDER.get())
                .emptyBackground(178, 78)
                .build(BreweryJEI.id("injection_molding"), info -> new MoldingCategory(info, Molding.MOLDER_ITEM));
        }

        static CreateRecipeCategory<MoldingRecipe> layup() {
            return new CreateRecipeCategory.Builder<MoldingRecipe>(MoldingRecipe.class)
                .addTypedRecipes(Layup.LAYUP)
                .catalyst(Layup.TABLE::get)
                .itemIcon(Layup.TABLE.get())
                .emptyBackground(178, 78)
                .build(BreweryJEI.id("layup"), info -> new MoldingCategory(info, Layup.TABLE_ITEM));
        }

        @Override
        protected void setRecipe(IRecipeLayoutBuilder builder, MoldingRecipe recipe, IFocusGroup focuses) {
            List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
            for (int i = 0; i < fluids.size(); i++)
                addFluidSlot(builder, 4 + i * 19, 8, fluids.get(i));

            List<Ingredient> items = recipe.getIngredients();
            for (int i = 0; i < items.size(); i++) {
                Ingredient ingredient = items.get(i);
                var slot = builder.addSlot(MoldingRecipe.isMouldIngredient(ingredient) ? RecipeIngredientRole.CATALYST
                    : RecipeIngredientRole.INPUT, 4 + i * 19, 30)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addIngredients(ingredient);
                if (MoldingRecipe.isMouldIngredient(ingredient))
                    slot.addRichTooltipCallback((view, tooltip) -> tooltip
                        .add(Component.translatable("createevenmorerecipes.jei.molding.mould_kept")));
            }

            List<ProcessingOutput> outputs = recipe.getRollableResults();
            for (int o = 0; o < outputs.size(); o++) {
                ProcessingOutput output = outputs.get(o);
                builder.addSlot(RecipeIngredientRole.OUTPUT, 130 + o * 19, 27)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));
            }
        }

        @Override
        protected void draw(MoldingRecipe recipe, IRecipeSlotsView recipeSlotsView, net.minecraft.client.gui.GuiGraphics graphics,
                            double mouseX, double mouseY) {
            AllGuiTextures.JEI_ARROW.render(graphics, 80, 33);
            GuiGameElement.of(machine.get()).scale(1.5).at(81, 4).render(graphics);
        }
    }
}
