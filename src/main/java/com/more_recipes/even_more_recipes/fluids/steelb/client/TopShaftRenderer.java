package com.more_recipes.even_more_recipes.fluids.steelb.client;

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

/** Draws the spinning half-shaft sticking out of the TOP of a kinetic chemistry machine (the heat comes from below). Like {@code BottomShaftRenderer}. */
public class TopShaftRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

    public TopShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
    }

    public static <T extends KineticBlockEntity> SimpleBlockEntityVisualizer.Factory<T> visual() {
        // Create's SHAFT_HALF model points south, so rotate it from SOUTH to UP.
        return (context, be, partialTick) -> new OrientedRotatingVisual<>(context, be, partialTick,
            Direction.SOUTH, Direction.UP, Models.partial(AllPartialModels.SHAFT_HALF));
    }
}
