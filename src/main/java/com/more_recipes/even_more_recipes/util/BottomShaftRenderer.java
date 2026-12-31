package com.more_recipes.even_more_recipes.util;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the spinning half-shaft sticking out of the bottom of a block powered from below (the Mechanical
 * Gunsmith). Like {@link BackShaftRenderer}: {@link #visual()} with Flywheel, the renderer itself without.
 */
public class BottomShaftRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

    private final Direction side;

    public BottomShaftRenderer(BlockEntityRendererProvider.Context context) {
        this(context, Direction.DOWN);
    }

    /** With the shaft on another side: {@code UP} for machines heated from below. */
    public BottomShaftRenderer(BlockEntityRendererProvider.Context context, Direction side) {
        super(context);
        this.side = side;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, side);
    }

    public static <T extends KineticBlockEntity> SimpleBlockEntityVisualizer.Factory<T> visual() {
        return visual(Direction.DOWN);
    }

    public static <T extends KineticBlockEntity> SimpleBlockEntityVisualizer.Factory<T> visual(Direction side) {
        // Create's SHAFT_HALF model points south, so rotate it from SOUTH to the side.
        return (context, be, partialTick) -> new OrientedRotatingVisual<>(context, be, partialTick,
            Direction.SOUTH, side, Models.partial(AllPartialModels.SHAFT_HALF));
    }
}
