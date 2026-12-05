package com.more_recipes.even_more_recipes.workshop.trip_hammer.client;

import java.util.function.Consumer;

import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlock;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;

/** The Trip Hammer's shaft and dropping head with Flywheel on (Create's PressVisual with our head). */
public class TripHammerVisual extends ShaftVisual<TripHammerBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance head;

    public TripHammerVisual(VisualizationContext context, TripHammerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        head = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(TripHammerClient.HEAD)).createInstance();
        head.rotation(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(TripHammerBlock.HORIZONTAL_FACING))));
        transform(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transform(ctx.partialTick());
    }

    private void transform(float partialTick) {
        float drop = blockEntity.headOffset(partialTick) * TripHammerBlockEntity.HEAD_DROP;
        head.position(getVisualPosition())
            .translatePosition(0, -drop, 0)
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(head);
    }

    @Override
    protected void _delete() {
        super._delete();
        head.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(head);
    }
}
