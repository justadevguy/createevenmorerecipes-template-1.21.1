package com.more_recipes.even_more_recipes.compat.jei.gemworks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.gasworks.acetylene.Acetylene;
import com.more_recipes.even_more_recipes.gasworks.acetylene.AcetyleneRecipe;
import com.more_recipes.even_more_recipes.gasworks.acetylene.CarbideSmeltingRecipe;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.jei.FlotationCategory;
import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.gemworks.Gemworks;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdGrowing;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdGrowingRecipe;
import com.more_recipes.even_more_recipes.gemworks.hpht.HphtPressing;
import com.more_recipes.even_more_recipes.gemworks.lapidary.Faceting;
import com.more_recipes.even_more_recipes.gemworks.lapidary.FacetingRecipe;
import com.more_recipes.even_more_recipes.gemworks.hpht.HphtPressingRecipe;
import com.more_recipes.even_more_recipes.gemworks.verneuil.FlameFusion;
import com.more_recipes.even_more_recipes.gemworks.verneuil.FlameFusionRecipe;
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
import net.minecraft.world.level.block.Block;

/**
 * JEI page of a Gemworks lab machine ({@code hpht_pressing}, {@code cvd_growing}): the item inputs (identical entries
 * merged into one counted slot) and, for the CVD Reactor, the feed gas on the left, an arrow under the machine, the
 * results on the right and Create's heat bar at the bottom with the burner that gives the heat. The machine is the
 * catalyst. Title lang key {@code createevenmorerecipes.recipe.<id>}; info keys {@code createevenmorerecipes.info.gemworks.*}.
 */
@ParametersAreNonnullByDefault
public class GemworksCategory<R extends GemRecipe> extends CreateRecipeCategory<R> {

    /** The purple of the Ultra flames, for the heat text. */
    private static final int ULTRA_COLOR = 0xB07CFF;

    private final Supplier<Block> machine;

    private GemworksCategory(Info<R> info, Supplier<Block> machine) {
        super(info);
        this.machine = machine;
    }

    public static CreateRecipeCategory<HphtPressingRecipe> hpht() {
        Supplier<Block> machine = () -> Gemworks.HPHT_PRESS.block().get();
        return new CreateRecipeCategory.Builder<HphtPressingRecipe>(HphtPressingRecipe.class)
            .addTypedRecipes(HphtPressing.TYPE)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hpht_pressing"),
                info -> new GemworksCategory<>(info, machine));
    }

    public static CreateRecipeCategory<CvdGrowingRecipe> cvd() {
        Supplier<Block> machine = () -> Gemworks.CVD_REACTOR.block().get();
        return new CreateRecipeCategory.Builder<CvdGrowingRecipe>(CvdGrowingRecipe.class)
            .addTypedRecipes(CvdGrowing.TYPE)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cvd_growing"),
                info -> new GemworksCategory<>(info, machine));
    }

    public static CreateRecipeCategory<FlameFusionRecipe> verneuil() {
        Supplier<Block> machine = () -> Gemworks.VERNEUIL_FURNACE.block().get();
        return new CreateRecipeCategory.Builder<FlameFusionRecipe>(FlameFusionRecipe.class)
            .addTypedRecipes(FlameFusion.TYPE)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "flame_fusion"),
                info -> new GemworksCategory<>(info, machine));
    }

    public static CreateRecipeCategory<FacetingRecipe> lapidary() {
        Supplier<Block> machine = () -> Gemworks.LAPIDARY_BENCH.block().get();
        return new CreateRecipeCategory.Builder<FacetingRecipe>(FacetingRecipe.class)
            .addTypedRecipes(Faceting.TYPE)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "faceting"),
                info -> new GemworksCategory<>(info, machine));
    }

    public static CreateRecipeCategory<CarbideSmeltingRecipe> carbide() {
        Supplier<Block> machine = () -> Acetylene.CARBIDE_FURNACE.block().get();
        return new CreateRecipeCategory.Builder<CarbideSmeltingRecipe>(CarbideSmeltingRecipe.class)
            .addTypedRecipes(Acetylene.CARBIDE_SMELTING)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "carbide_smelting"),
                info -> new GemworksCategory<>(info, machine));
    }

    public static CreateRecipeCategory<AcetyleneRecipe> acetylene() {
        Supplier<Block> machine = () -> Acetylene.GENERATOR.block().get();
        return new CreateRecipeCategory.Builder<AcetyleneRecipe>(AcetyleneRecipe.class)
            .addTypedRecipes(Acetylene.ACETYLENE_GENERATION)
            .catalyst(machine::get)
            .itemIcon(machine.get())
            .emptyBackground(178, 100)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "acetylene_generation"),
                info -> new GemworksCategory<>(info, machine));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, R recipe, IFocusGroup focuses) {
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
            addFluidSlot(builder, 14 + i * 19, 31, recipe.input());

        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + o * 19, 31)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        List<net.neoforged.neoforge.fluids.FluidStack> fluids = recipe.getFluidResults();
        for (int o = 0; o < fluids.size(); o++)
            addFluidSlot(builder, 121 + (items.size() + o) * 19, 31, fluids.get(o));

        HeatCondition heat = recipe.heat();
        if (!heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81)
                .addItemStacks(recipe.ultra()
                    ? List.of(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().asItem().getDefaultInstance(),
                        com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER_ITEM.toStack())
                    : List.of(AllBlocks.BLAZE_BURNER.asStack()));
        if (!heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81)
                .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(R recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 80, 34);
        GuiGameElement.of(machine.get().asItem())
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

    /** The machines' info pages. */
    public static void registerInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(Gemworks.HPHT_PRESS.stack(), Component.translatable("createevenmorerecipes.info.gemworks.hpht_press"));
        registration.addItemStackInfo(Gemworks.CVD_REACTOR.stack(), Component.translatable("createevenmorerecipes.info.gemworks.cvd_reactor"));
        registration.addItemStackInfo(Gemworks.VERNEUIL_FURNACE.stack(), Component.translatable("createevenmorerecipes.info.gemworks.verneuil_furnace"));
        registration.addItemStackInfo(Gemworks.LAPIDARY_BENCH.stack(), Component.translatable("createevenmorerecipes.info.gemworks.lapidary_bench"));
    }
}
