package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.weathering.Weathering;
import com.more_recipes.even_more_recipes.frontier.weathering.WeatheringRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** JEI page for Bulk Weathering: Create's fan scene with an oxidized copper grate in front of the fan. */
public class FanWeatheringCategory extends ProcessingViaFanCategory.MultiOutput<WeatheringRecipe> {

    public FanWeatheringCategory(Info<WeatheringRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<WeatheringRecipe> create() {
        return new CreateRecipeCategory.Builder<WeatheringRecipe>(WeatheringRecipe.class)
            .addTypedRecipes(Weathering.TYPE_INFO)
            .catalystStack(FanWeatheringCategory::namedFan)
            .catalyst(() -> Items.OXIDIZED_COPPER_GRATE)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.OXIDIZED_COPPER_GRATE)
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("fan_weathering"), FanWeatheringCategory::new);
    }

    /** An Encased Fan labelled "Fan behind an Oxidized Copper Grate" (lang key createevenmorerecipes.recipe.fan_weathering.fan). */
    private static ItemStack namedFan() {
        ItemStack stack = AllBlocks.ENCASED_FAN.asStack();
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe.fan_weathering.fan")
            .withStyle(style -> style.withItalic(false)));
        return stack;
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        GuiGameElement.of(Blocks.OXIDIZED_COPPER_GRATE.defaultBlockState())
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
