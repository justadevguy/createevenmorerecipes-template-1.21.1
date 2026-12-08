package com.more_recipes.even_more_recipes.millworks.mills.client;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.millworks.mills.TumblerBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import net.minecraft.core.Direction.Axis;

/** The Tumbler's drum with Flywheel on: one rotating instance about the X axis (the model is built along X). */
public class TumblerVisual extends KineticBlockEntityVisual<TumblerBlockEntity> implements SimpleTickableVisual {

    private final RotatingInstance drum;

    public TumblerVisual(VisualizationContext context, TumblerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        drum = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(MillMachinesClient.DRUM))
            .createInstance()
            .setup(blockEntity, Axis.X)
            .setPosition(getVisualPosition());
        drum.setChanged();
    }

    @Override
    public void update(float pt) {
        drum.setup(blockEntity, Axis.X).setChanged();
    }

    @Override
    public void tick(Context context) {
        applyOverstressEffect(blockEntity, drum);
    }

    @Override
    public void updateLight(float partialTick) {
        relight(drum);
    }

    @Override
    protected void _delete() {
        drum.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(drum);
    }
}
