package com.more_recipes.even_more_recipes.util;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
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
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;

/**
 * Draws the spinning half-shaft sticking out of the back (the face opposite FACING) of a
 * {@link DirectionalKineticBlock}: the Encased Fan Extension and the Packager Drive.
 *
 * Two paths, like every Create kinetic block:
 *  - {@link #visual()} is used when Flywheel instancing is on (the default). Create's renderer skips drawing then.
 *  - The renderer itself is the fallback when Flywheel is off (e.g. some shader packs).
 */
public class BackShaftRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

    public BackShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, shaftSide(state));
    }

    public static <T extends KineticBlockEntity> SimpleBlockEntityVisualizer.Factory<T> visual() {
        // Create's SHAFT_HALF model points south, so rotate it from SOUTH to the back face.
        return (context, be, partialTick) -> new OrientedRotatingVisual<>(context, be, partialTick,
            Direction.SOUTH, shaftSide(be.getBlockState()), Models.partial(AllPartialModels.SHAFT_HALF));
    }

    private static Direction shaftSide(BlockState state) {
        return (state.hasProperty(DirectionalKineticBlock.FACING) ? state.getValue(DirectionalKineticBlock.FACING)
            : state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)).getOpposite();
    }
}
