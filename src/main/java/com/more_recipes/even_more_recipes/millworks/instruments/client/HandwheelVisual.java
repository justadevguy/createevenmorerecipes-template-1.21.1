package com.more_recipes.even_more_recipes.millworks.instruments.client;

import java.util.function.Consumer;

import org.joml.Quaternionf;

import com.more_recipes.even_more_recipes.millworks.instruments.BronzeHandwheelBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Create's Hand Crank visual with the Handwheel's own base and wheel partials. */
public class HandwheelVisual extends KineticBlockEntityVisual<BronzeHandwheelBlockEntity> implements SimpleDynamicVisual {

    private final RotatingInstance base;
    private final TransformedInstance wheel;

    public HandwheelVisual(VisualizationContext context, BronzeHandwheelBlockEntity be, float partialTick) {
        super(context, be, partialTick);
        wheel = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(MillInstrumentsClient.HANDWHEEL_WHEEL))
            .createInstance();
        turn(partialTick);
        base = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(MillInstrumentsClient.HANDWHEEL_BASE))
            .createInstance();
        base.setup(blockEntity).setPosition(getVisualPosition()).rotateToFace(blockState.getValue(BlockStateProperties.FACING))
            .setChanged();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        turn(ctx.partialTick());
    }

    private void turn(float partialTick) {
        Direction facing = blockState.getValue(BlockStateProperties.FACING);
        float angle = AngleHelper.rad(blockEntity.getIndependentAngle(partialTick));
        wheel.setIdentityTransform()
            .translate(getVisualPosition())
            .center()
            .rotate(angle, Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis()))
            .rotate(new Quaternionf().rotateTo(0, 0, -1, facing.getStepX(), facing.getStepY(), facing.getStepZ()))
            .uncenter()
            .setChanged();
    }

    @Override
    public void update(float partialTick) {
        base.setup(blockEntity).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(wheel, base);
    }

    @Override
    protected void _delete() {
        wheel.delete();
        base.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(wheel);
        consumer.accept(base);
    }
}
