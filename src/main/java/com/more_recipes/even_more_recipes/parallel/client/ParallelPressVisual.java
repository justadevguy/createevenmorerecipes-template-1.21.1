package com.more_recipes.even_more_recipes.parallel.client;

import java.util.function.Consumer;

import org.joml.Quaternionf;

import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.world.phys.Vec3;

/** The shaft plus a press head over each lane, all moving with the one shared stroke. */
public class ParallelPressVisual extends ShaftVisual<MechanicalPressBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance[] heads;
    private final Vec3[] lanes;

    public ParallelPressVisual(VisualizationContext context, MechanicalPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        lanes = ParallelPartials.laneOffsets(blockState);
        Quaternionf q = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(MechanicalPressBlock.HORIZONTAL_FACING)));
        heads = new OrientedInstance[lanes.length];
        for (int i = 0; i < heads.length; i++) {
            heads[i] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(ParallelPartials.pressHead(blockState)))
                .createInstance();
            heads[i].rotation(q);
        }
        transformModels(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transformModels(ctx.partialTick());
    }

    private void transformModels(float pt) {
        PressingBehaviour pressing = blockEntity.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(pt) * pressing.mode.headOffset;
        for (int i = 0; i < heads.length; i++)
            heads[i].position(getVisualPosition())
                .translatePosition((float) lanes[i].x, (float) lanes[i].y - headOffset, (float) lanes[i].z)
                .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(heads);
    }

    @Override
    protected void _delete() {
        super._delete();
        for (OrientedInstance head : heads)
            head.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        for (OrientedInstance head : heads)
            consumer.accept(head);
    }
}
