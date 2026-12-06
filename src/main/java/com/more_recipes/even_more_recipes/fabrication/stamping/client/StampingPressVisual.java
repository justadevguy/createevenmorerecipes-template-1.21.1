package com.more_recipes.even_more_recipes.fabrication.stamping.client;

import java.util.function.Consumer;

import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlock;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import org.joml.Quaternionf;

/** The Stamping Press's shaft and dropping head(s) with Flywheel on (Create's PressVisual with our head), one per lane. */
public class StampingPressVisual extends ShaftVisual<StampingPressBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance[] heads;
    private final BlockPos[] offsets;

    public StampingPressVisual(VisualizationContext context, StampingPressBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        int lanes = blockEntity.laneCount();
        heads = new OrientedInstance[lanes];
        offsets = new BlockPos[lanes];
        Quaternionf facing = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(StampingPressBlock.HORIZONTAL_FACING)));
        for (int lane = 0; lane < lanes; lane++) {
            offsets[lane] = blockEntity.laneOffset(lane);
            heads[lane] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(StampingClient.headFor(blockState)))
                .createInstance();
            heads[lane].rotation(facing);
        }
        transform(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        transform(ctx.partialTick());
    }

    private void transform(float partialTick) {
        float drop = blockEntity.headOffset(partialTick) * StampingPressBlockEntity.HEAD_DROP;
        for (int lane = 0; lane < heads.length; lane++) {
            BlockPos offset = offsets[lane];
            heads[lane].position(getVisualPosition())
                .translatePosition(offset.getX(), offset.getY() - drop, offset.getZ())
                .setChanged();
        }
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
