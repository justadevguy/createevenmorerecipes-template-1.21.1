package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.freezing.Freezing;
import com.more_recipes.even_more_recipes.freezing.FreezingRecipe;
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

/** JEI page for Bulk Freezing: Create's fan scene with powder snow in front of the fan. */
public class FanFreezingCategory extends ProcessingViaFanCategory.MultiOutput<FreezingRecipe> {

    public FanFreezingCategory(Info<FreezingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link ChillerJEI}. */
    public static CreateRecipeCategory<FreezingRecipe> create() {
        return new CreateRecipeCategory.Builder<FreezingRecipe>(FreezingRecipe.class)
            .addTypedRecipes(Freezing.TYPE_INFO)
            .catalystStack(FanFreezingCategory::namedFan)
            .catalyst(() -> Items.POWDER_SNOW_BUCKET)
            .catalyst(() -> Items.CAULDRON)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.POWDER_SNOW_BUCKET)
            .emptyBackground(178, 72)
            .build(ChillerJEI.id("fan_freezing"), FanFreezingCategory::new);
    }

    /** An Encased Fan labelled "Fan behind Powder Snow" (lang key createevenmorerecipes.recipe.fan_freezing.fan). */
    private static ItemStack namedFan() {
        ItemStack stack = AllBlocks.ENCASED_FAN.asStack();
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe.fan_freezing.fan")
            .withStyle(style -> style.withItalic(false)));
        return stack;
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        GuiGameElement.of(Blocks.POWDER_SNOW.defaultBlockState())
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
