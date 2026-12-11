package com.more_recipes.even_more_recipes.fluids2.hydraulics.client;

import java.util.function.Consumer;

import org.joml.Quaternionf;

import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.press.HydrostaticPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;

/** Create's PressVisual without the shaft: only the head moves. */
public class HydrostaticPressVisual extends AbstractBlockEntityVisual<MechanicalPressBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance pressHead;

    public HydrostaticPressVisual(VisualizationContext context, MechanicalPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        boolean compressed = ((HydrostaticPressBlock) blockState.getBlock()).multiplier() > 3;
        pressHead = instancerProvider().instancer(InstanceTypes.ORIENTED,
            Models.partial(compressed ? HydraulicsPartials.COMPRESSED_PRESS_HEAD : HydraulicsPartials.PRESS_HEAD)).createInstance();
        Quaternionf q = Axis.YP
            .rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(MechanicalPressBlock.HORIZONTAL_FACING)));
        pressHead.rotation(q);
        transformModels(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transformModels(ctx.partialTick());
    }

    private void transformModels(float pt) {
        PressingBehaviour pressing = blockEntity.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(pt) * pressing.mode.headOffset;
        pressHead.position(getVisualPosition())
            .translatePosition(0, -headOffset, 0)
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(pressHead);
    }

    @Override
    protected void _delete() {
        pressHead.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(pressHead);
    }
}
