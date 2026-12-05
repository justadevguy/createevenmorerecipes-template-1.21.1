package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.growing.GrowingRecipe;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.Blocks;

/** JEI page for Bulk Growing: Create's fan scene with a sapling in front of the fan. */
public class FanGrowingCategory extends ProcessingViaFanCategory.MultiOutput<GrowingRecipe> {

    public FanGrowingCategory(Info<GrowingRecipe> info) {
        super(info);
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        GuiGameElement.of(Blocks.OAK_SAPLING.defaultBlockState())
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
