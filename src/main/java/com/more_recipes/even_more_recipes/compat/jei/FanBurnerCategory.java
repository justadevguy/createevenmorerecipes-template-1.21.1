package com.more_recipes.even_more_recipes.compat.jei;

import java.util.function.Supplier;

import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * JEI page for a fan blowing through a Blaze Burner (Bulk Melting, Bulk Fluxing). Same layout as Create's fan
 * pages; the block behind the fan is a burner cage with a blaze head and rods, placed the way Create's
 * AnimatedBlazeBurner places them relative to the cage.
 */
public class FanBurnerCategory<T extends StandardProcessingRecipe<?>> extends ProcessingViaFanCategory.MultiOutput<T> {

    private final Supplier<BlockState> burner;
    private final PartialModel head;
    private final PartialModel rods;

    public FanBurnerCategory(Info<T> info, Supplier<BlockState> burner, PartialModel head, PartialModel rods) {
        super(info);
        this.burner = burner;
        this.head = head;
        this.rods = rods;
    }

    @Override
    protected AllGuiTextures getBlockShadow() {
        return AllGuiTextures.JEI_LIGHT;
    }

    @Override
    protected void renderAttachedBlock(GuiGraphics graphics) {
        float bob = (Mth.sin(AnimationTickHolder.getRenderTime() / 16f) + 0.5f) / 16f;

        AnimatedKinetics.defaultBlockElement(burner.get())
            .atLocal(0, 0, 2)
            .scale(SCALE)
            .render(graphics);
        AnimatedKinetics.defaultBlockElement(head)
            .atLocal(1, .15, 3)
            .rotate(0, 180, 0)
            .scale(SCALE)
            .render(graphics);
        AnimatedKinetics.defaultBlockElement(rods)
            .atLocal(1, .05 + bob, 3)
            .rotate(0, 180, 0)
            .scale(SCALE)
            .render(graphics);
    }
}
