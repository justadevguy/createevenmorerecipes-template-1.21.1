package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

/** Create's MixerVisual with the recoloured pole and whisk. */
public class CompressedMixerVisual extends SingleAxisRotatingVisual<MechanicalMixerBlockEntity> implements SimpleDynamicVisual {

    private final RotatingInstance mixerHead;
    private final OrientedInstance mixerPole;
    private final MechanicalMixerBlockEntity mixer;

    public CompressedMixerVisual(VisualizationContext context, MechanicalMixerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(AllPartialModels.SHAFTLESS_COGWHEEL));
        this.mixer = blockEntity;
        mixerHead = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(CompressedKineticPartials.MIXER_HEAD))
            .createInstance();
        mixerHead.setRotationAxis(Direction.Axis.Y);
        mixerPole = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(CompressedKineticPartials.MIXER_POLE))
            .createInstance();
        animate(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        animate(ctx.partialTick());
    }

    private void animate(float pt) {
        float headOffset = mixer.getRenderedHeadOffset(pt);
        mixerPole.position(getVisualPosition())
            .translatePosition(0, -headOffset, 0)
            .setChanged();
        mixerHead.setPosition(getVisualPosition())
            .nudge(0, -headOffset, 0)
            .setRotationalSpeed(mixer.getRenderedHeadRotationSpeed(pt) * 2 * RotatingInstance.SPEED_MULTIPLIER)
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(pos.below(), mixerHead);
        relight(mixerPole);
    }

    @Override
    protected void _delete() {
        super._delete();
        mixerHead.delete();
        mixerPole.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(mixerHead);
        consumer.accept(mixerPole);
    }
}
