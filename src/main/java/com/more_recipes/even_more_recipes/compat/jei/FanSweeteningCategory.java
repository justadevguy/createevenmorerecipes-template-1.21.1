package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.sweetening.SweeteningRecipe;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.Blocks;

/** JEI page for Bulk Sweetening: Create's fan scene with sugar cane in front of the fan. */
public class FanSweeteningCategory extends ProcessingViaFanCategory.MultiOutput<SweeteningRecipe> {

    public FanSweeteningCategory(Info<SweeteningRecipe> info) {
        super(info);
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        GuiGameElement.of(Blocks.SUGAR_CANE.defaultBlockState())
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
