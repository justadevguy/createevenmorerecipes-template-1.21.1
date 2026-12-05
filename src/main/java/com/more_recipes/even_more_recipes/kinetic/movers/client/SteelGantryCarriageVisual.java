package com.more_recipes.even_more_recipes.kinetic.movers.client;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.kinetic.movers.SteelGantryCarriageBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * Create's {@code GantryCarriageVisual} with the steel pinion. Create's hard-codes its own partial, so this is a copy;
 * the pinion turns {@value SteelMovers#SPEED_MULTIPLIER}x as fast, matching the carriage's speed along the rack.
 */
public class SteelGantryCarriageVisual extends ShaftVisual<SteelGantryCarriageBlockEntity> implements SimpleDynamicVisual {

    private final TransformedInstance gantryCogs;
    private final Direction facing;
    private final boolean alongFirst;
    private final Direction.Axis rotationAxis;
    private final float rotationMult;
    private final BlockPos visualPos;
    private float lastAngle = Float.NaN;

    public SteelGantryCarriageVisual(VisualizationContext context, SteelGantryCarriageBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);

        gantryCogs = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(SteelMoversClient.STEEL_GANTRY_COGS))
            .createInstance();

        facing = blockState.getValue(GantryCarriageBlock.FACING);
        alongFirst = blockState.getValue(GantryCarriageBlock.AXIS_ALONG_FIRST_COORDINATE);
        rotationAxis = KineticBlockEntityRenderer.getRotationAxisOf(blockEntity);
        rotationMult = SteelGantryCarriageRenderer.rotationMultiplier(gantryAxis(rotationAxis, facing), facing)
            * SteelMovers.SPEED_MULTIPLIER;
        visualPos = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? blockEntity.getBlockPos()
            : blockEntity.getBlockPos().relative(facing.getOpposite());

        animateCogs(cogAngle());
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        float cogAngle = cogAngle();
        if (Mth.equal(cogAngle, lastAngle))
            return;
        animateCogs(cogAngle);
    }

    private float cogAngle() {
        return GantryCarriageRenderer.getAngleForBE(blockEntity, visualPos, rotationAxis) * rotationMult;
    }

    private void animateCogs(float cogAngle) {
        lastAngle = cogAngle;
        gantryCogs.setIdentityTransform()
            .translate(getVisualPosition())
            .center()
            .rotateYDegrees(AngleHelper.horizontalAngle(facing))
            .rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
            .rotateYDegrees(alongFirst ^ facing.getAxis() == Direction.Axis.X ? 0 : 90)
            .translate(0, -9 / 16f, 0)
            .rotateXDegrees(-cogAngle)
            .translate(0, 9 / 16f, 0)
            .uncenter()
            .setChanged();
    }

    static Direction.Axis gantryAxis(Direction.Axis rotationAxis, Direction facing) {
        Direction.Axis gantryAxis = Direction.Axis.X;
        for (Direction.Axis axis : Iterate.axes)
            if (axis != rotationAxis && axis != facing.getAxis())
                gantryAxis = axis;
        return gantryAxis;
    }

    @Override
    public void updateLight(float partialTick) {
        relight(gantryCogs, rotatingModel);
    }

    @Override
    protected void _delete() {
        super._delete();
        gantryCogs.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(gantryCogs);
    }
}
