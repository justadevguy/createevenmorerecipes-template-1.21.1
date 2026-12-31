package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI page of the Steel B chemistry machines (Hydrotreating, Steam Cracking, Polymerizing, Prilling): the fluids (and
 * the catalyst) on the left, the machine in the middle, fluids and items on the right, Create's heat bar at the bottom
 * for the types that can be heated.
 */
@ParametersAreNonnullByDefault
public class ChemCategory extends CreateRecipeCategory<ChemRecipe> {

    private final ChemRecipe.Kind kind;
    private final ItemLike machine;

    public ChemCategory(Info<ChemRecipe> info, ChemRecipe.Kind kind, ItemLike machine) {
        super(info);
        this.kind = kind;
        this.machine = machine;
    }

    public static CreateRecipeCategory<ChemRecipe> create(ChemRecipe.Kind kind, ItemLike machine) {
        var builder = new CreateRecipeCategory.Builder<ChemRecipe>(ChemRecipe.class)
            .addTypedRecipes(kind.type)
            .catalyst(() -> machine);
        if (kind == ChemRecipe.Kind.POLYMERIZING)
            builder = builder.catalyst(com.more_recipes.even_more_recipes.fluids.polymerizer.Polymerizers.COMPRESSED_POLYMERIZER::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.POLYMERIZER.block()::get);
        else if (kind == ChemRecipe.Kind.HYDROTREATING)
            builder = builder.catalyst(com.more_recipes.even_more_recipes.fluids.hydrotreater.Hydrotreaters.COMPRESSED.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.HYDROTREATER.block()::get);
        else if (kind == ChemRecipe.Kind.STEAM_CRACKING)
            builder = builder.catalyst(com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackers.COMPRESSED.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.STEAM_CRACKER.block()::get);
        else if (kind == ChemRecipe.Kind.PRILLING)
            builder = builder.catalyst(com.more_recipes.even_more_recipes.fluids.prilling.PrillingTowers.COMPRESSED.block()::get)
                .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.PRILLING_TOWER.block()::get);
        return builder
            .itemIcon(machine)
            .emptyBackground(178, 103)
            .build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, kind.id),
                info -> new ChemCategory(info, kind, machine));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.getFluidIngredients().size(); i++)
            addFluidSlot(builder, 4, 8 + i * 19, recipe.getFluidIngredients().get(i));
        if (recipe.catalyst() != null)
            builder.addSlot(RecipeIngredientRole.CATALYST, 4, 50)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(recipe.catalyst());

        List<FluidStack> fluids = recipe.getFluidResults();
        for (int f = 0; f < fluids.size(); f++)
            addFluidSlot(builder, 121 + (f % 2) * 19, 8 + (f / 2) * 19, fluids.get(f));
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 121 + (o % 3) * 19, 50 + (o / 3) * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }

        HeatCondition heat = recipe.heat();
        if (kind.heat && !heat.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (kind.heat && !heat.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(ChemRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 70, 30);
        GuiGameElement.of(new ItemStack(machine)).scale(1.5).at(69, 4).render(graphics);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.chem.time", recipe.time() / 20f),
            4, 70, 0xFF808080, false);
        if (kind == ChemRecipe.Kind.PRILLING)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.prilling.height"), 40, 70, 0xFF808080, false);
        if (recipe.pressure() != PressureLevel.NONE)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.recipe.pressure",
                Component.translatable("createevenmorerecipes.pressure." + recipe.pressure().key())), 26, 60, 0xFF2A7FB0, false);
        if (!kind.heat)
            return;
        HeatCondition heat = recipe.heat();
        boolean noHeat = heat == HeatCondition.NONE;
        (noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 80);
        Component text = recipe.ultra() ? Component.translatable("createevenmorerecipes.recipe.chem.ultra")
            : CreateLang.translateDirect(heat.getTranslationKey());
        graphics.drawString(font, text, 9, 86, recipe.ultra() ? 0xFFE0A0FF : heat.getColor(), false);
    }
}
