package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** JEI page for Bulk Charring (lit Fire Pit) and Bulk Roasting (lit Fireplace): Create's fan scene with the lit catalyst in front. */
public class FanPyroCategory<R extends StandardProcessingRecipe<?>> extends ProcessingViaFanCategory.MultiOutput<R> {

    private final boolean firePit;

    public FanPyroCategory(Info<R> info, boolean firePit) {
        super(info);
        this.firePit = firePit;
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        BlockState state = (firePit ? Pyro.FIRE_PIT : Pyro.FIREPLACE).get().defaultBlockState().setValue(BlockStateProperties.LIT, true);
        GuiGameElement.of(state)
            .scale(SCALE)
            .atLocal(0, 0, 2)
            .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
            .render(graphics);
    }
}
