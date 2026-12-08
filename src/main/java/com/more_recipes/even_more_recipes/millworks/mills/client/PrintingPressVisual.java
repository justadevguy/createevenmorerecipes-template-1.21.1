package com.more_recipes.even_more_recipes.millworks.mills.client;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.millworks.mills.PrintingPressBlockEntity;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;

/** The Printing Press with Flywheel on: the spinning cam (Create's single-axis visual) and the platen, moved every frame. */
public class PrintingPressVisual extends SingleAxisRotatingVisual<PrintingPressBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance platen;

    public PrintingPressVisual(VisualizationContext context, PrintingPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(MillMachinesClient.CAM));
        platen = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(MillMachinesClient.PLATEN)).createInstance();
        transform();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transform();
    }

    private void transform() {
        platen.position(getVisualPosition())
            .translatePosition(0, -blockEntity.platenPress() * PrintingPressRenderer.PLATEN_DROP, 0)
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(platen);
    }

    @Override
    protected void _delete() {
        super._delete();
        platen.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(platen);
    }
}
