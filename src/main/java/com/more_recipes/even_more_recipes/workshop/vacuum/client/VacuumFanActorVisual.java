package com.more_recipes.even_more_recipes.workshop.vacuum.client;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;

/** An Item Vacuum's fan turning at the moving RPM on a contraption (Flywheel on). */
public class VacuumFanActorVisual extends ActorVisual {

    private final TransformedInstance fan;
    private double rotation;
    private double previousRotation;

    public VacuumFanActorVisual(VisualizationContext visualizationContext, VirtualRenderWorld contraption,
                                MovementContext context, PartialModel model) {
        super(visualizationContext, contraption, context);
        fan = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(model)).createInstance();
    }

    @Override
    public void tick() {
        previousRotation = rotation;
        if (context.disabled)
            return;
        rotation = (rotation + VacuumClient.MOVING_DEGREES_PER_SECOND / 20) % 360;
    }

    @Override
    public void beginFrame() {
        fan.setIdentityTransform()
            .translate(context.localPos)
            .center()
            .rotateYDegrees((float) AngleHelper.angleLerp(AnimationTickHolder.getPartialTicks(), previousRotation, rotation))
            .uncenter()
            .setChanged();
    }

    @Override
    protected void _delete() {
        fan.delete();
    }
}
