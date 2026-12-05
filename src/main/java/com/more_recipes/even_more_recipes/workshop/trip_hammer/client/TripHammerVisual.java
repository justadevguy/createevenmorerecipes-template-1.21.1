package com.more_recipes.even_more_recipes.workshop.trip_hammer.client;

import java.util.function.Consumer;

import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.workshop.grinding.GrindingWheels;
import com.more_recipes.even_more_recipes.workshop.grinding.client.GrindingClient;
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
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import org.joml.Quaternionf;

/** The Trip Hammer's shaft and dropping head with Flywheel on (Create's PressVisual with our head). */
public class TripHammerVisual extends ShaftVisual<TripHammerBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance head;
    private final OrientedInstance grindHead;
    private final OrientedInstance wheel;
    private final Quaternionf facing;
    private boolean grinding;

    public TripHammerVisual(VisualizationContext context, TripHammerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        head = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(TripHammerClient.HEAD)).createInstance();
        grindHead = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(GrindingClient.GRINDING_HEAD)).createInstance();
        wheel = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(GrindingClient.GRINDING_WHEEL)).createInstance();
        facing = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(TripHammerBlock.HORIZONTAL_FACING)));
        head.rotation(facing);
        grindHead.rotation(facing);
        grinding = blockEntity.head() != GrindingWheels.HEAD; // forces the first visibility update
        transform(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transform(ctx.partialTick());
    }

    private void transform(float partialTick) {
        float drop = blockEntity.headOffset(partialTick) * TripHammerBlockEntity.HEAD_DROP;
        boolean nowGrinding = blockEntity.head() == GrindingWheels.HEAD;
        if (nowGrinding != grinding) {
            grinding = nowGrinding;
            head.setVisible(!grinding);
            grindHead.setVisible(grinding);
            wheel.setVisible(grinding);
        }
        head.position(getVisualPosition())
            .translatePosition(0, -drop, 0)
            .setChanged();
        if (!grinding)
            return;
        grindHead.position(getVisualPosition())
            .translatePosition(0, -drop, 0)
            .setChanged();
        float angle = (AnimationTickHolder.getRenderTime(blockEntity.getLevel()) * blockEntity.getSpeed() * 3f / 10) % 360 / 180 * (float) Math.PI;
        wheel.position(getVisualPosition())
            .translatePosition(0, -drop - GrindingClient.WHEEL_DROP, 0)
            .rotation(new Quaternionf(facing).rotateZ(angle))
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(head, grindHead, wheel);
    }

    @Override
    protected void _delete() {
        super._delete();
        head.delete();
        grindHead.delete();
        wheel.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(head);
        consumer.accept(grindHead);
        consumer.accept(wheel);
    }
}
