package com.more_recipes.even_more_recipes.kinetic.actors.client;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;

/** DrillActorVisual with the steel head (its head instance is package-private, so this is a copy). */
public class SteelDrillActorVisual extends ActorVisual {

    private final TransformedInstance drillHead;
    private final Direction facing;

    private double rotation;
    private double previousRotation;

    public SteelDrillActorVisual(VisualizationContext visualizationContext, VirtualRenderWorld contraption,
        MovementContext context) {
        super(visualizationContext, contraption, context);
        facing = context.state.getValue(DrillBlock.FACING);
        drillHead = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(SteelActorsClient.DRILL_HEAD))
            .createInstance();
    }

    @Override
    public void tick() {
        previousRotation = rotation;
        if (context.disabled || VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite()))
            return;
        rotation += context.getAnimationSpeed() / 20;
        rotation %= 360;
    }

    @Override
    public void beginFrame() {
        drillHead.setIdentityTransform()
            .translate(context.localPos)
            .center()
            .rotateToFace(facing.getOpposite())
            .rotateZDegrees((float) AngleHelper.angleLerp(AnimationTickHolder.getPartialTicks(), previousRotation, rotation))
            .uncenter()
            .setChanged();
    }

    @Override
    protected void _delete() {
        drillHead.delete();
    }
}
