package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.drying.Drying;
import com.more_recipes.even_more_recipes.drying.DryingRecipe;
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

/** JEI page for Bulk Drying: Create's fan scene with a hay block in front of the fan. */
public class FanDryingCategory extends ProcessingViaFanCategory.MultiOutput<DryingRecipe> {

    public FanDryingCategory(Info<DryingRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link WorkshopJEI}. */
    public static CreateRecipeCategory<DryingRecipe> create() {
        return new CreateRecipeCategory.Builder<DryingRecipe>(DryingRecipe.class)
            .addTypedRecipes(Drying.TYPE_INFO)
            .catalystStack(FanDryingCategory::namedFan)
            .catalyst(() -> Items.HAY_BLOCK)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.HAY_BLOCK)
            .emptyBackground(178, 72)
            .build(WorkshopJEI.id("fan_drying"), FanDryingCategory::new);
    }

    /** An Encased Fan labelled "Fan behind a Hay Block" (lang key createevenmorerecipes.recipe.fan_drying.fan). */
    private static ItemStack namedFan() {
        ItemStack stack = AllBlocks.ENCASED_FAN.asStack();
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe.fan_drying.fan")
            .withStyle(style -> style.withItalic(false)));
        return stack;
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        GuiGameElement.of(Blocks.HAY_BLOCK.defaultBlockState())
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
