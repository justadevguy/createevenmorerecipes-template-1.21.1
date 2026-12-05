package com.more_recipes.even_more_recipes.kinetic.wireless.client;

import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

/** The shaft through the casing (turned to the block's axis) and the antenna, spinning about Y at the same speed. */
public class WirelessVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T> implements SimpleTickableVisual {

    private final RotatingInstance shaft;
    private final RotatingInstance antenna;

    public WirelessVisual(VisualizationContext context, T blockEntity, float partialTick, PartialModel antennaModel) {
        super(context, blockEntity, partialTick);
        shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT))
            .createInstance()
            .rotateToFace(Direction.UP, rotationAxis())
            .setup(blockEntity)
            .setPosition(getVisualPosition());
        shaft.setChanged();
        antenna = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(antennaModel))
            .createInstance()
            .setup(blockEntity, Axis.Y)
            .setPosition(getVisualPosition());
        antenna.setChanged();
    }

    @Override
    public void update(float partialTick) {
        shaft.setup(blockEntity).setChanged();
        antenna.setup(blockEntity, Axis.Y).setChanged();
    }

    @Override
    public void tick(Context context) {
        applyOverstressEffect(blockEntity, shaft, antenna);
    }

    @Override
    public void updateLight(float partialTick) {
        relight(shaft, antenna);
    }

    @Override
    protected void _delete() {
        shaft.delete();
        antenna.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(shaft);
        consumer.accept(antenna);
    }
}
