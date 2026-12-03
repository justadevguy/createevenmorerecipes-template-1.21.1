package com.more_recipes.even_more_recipes.parallel.client;

import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.content.kinetics.base.RotatingInstance;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** The cog, plus a pole and spinning whisk over each lane, all on the one shared stroke. */
public class ParallelMixerVisual extends SingleAxisRotatingVisual<MechanicalMixerBlockEntity> implements SimpleDynamicVisual {

    private final RotatingInstance[] heads;
    private final OrientedInstance[] poles;
    private final Vec3[] lanes;

    public ParallelMixerVisual(VisualizationContext context, MechanicalMixerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick, Models.partial(AllPartialModels.SHAFTLESS_COGWHEEL));
        lanes = ParallelPartials.laneOffsets(blockState);
        heads = new RotatingInstance[lanes.length];
        poles = new OrientedInstance[lanes.length];
        for (int i = 0; i < lanes.length; i++) {
            heads[i] = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(ParallelPartials.mixerHead(blockState)))
                .createInstance();
            heads[i].setRotationAxis(Direction.Axis.Y);
            poles[i] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(ParallelPartials.mixerPole(blockState)))
                .createInstance();
        }
        animate(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        animate(ctx.partialTick());
    }

    private void animate(float pt) {
        float headOffset = blockEntity.getRenderedHeadOffset(pt);
        float speed = blockEntity.getRenderedHeadRotationSpeed(pt) * 2 * RotatingInstance.SPEED_MULTIPLIER;
        for (int i = 0; i < lanes.length; i++) {
            float x = (float) lanes[i].x, z = (float) lanes[i].z;
            poles[i].position(getVisualPosition())
                .translatePosition(x, -headOffset, z)
                .setChanged();
            heads[i].setPosition(getVisualPosition())
                .nudge(x, -headOffset, z)
                .setRotationalSpeed(speed)
                .setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        for (int i = 0; i < lanes.length; i++) {
            BlockPos lane = pos.offset((int) lanes[i].x, 0, (int) lanes[i].z);
            relight(lane.below(), heads[i]);
            relight(lane, poles[i]);
        }
    }

    @Override
    protected void _delete() {
        super._delete();
        for (int i = 0; i < lanes.length; i++) {
            heads[i].delete();
            poles[i].delete();
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        for (int i = 0; i < lanes.length; i++) {
            consumer.accept(heads[i]);
            consumer.accept(poles[i]);
        }
    }
}
