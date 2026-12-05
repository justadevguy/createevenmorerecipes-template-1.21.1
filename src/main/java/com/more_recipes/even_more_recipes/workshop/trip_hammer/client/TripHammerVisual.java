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
import net.minecraft.core.BlockPos;
import org.joml.Quaternionf;

/**
 * Every Trip Hammer tier's shaft and dropping head(s) with Flywheel on (Create's PressVisual with our head): one head,
 * grinding head and wheel per lane (three on a Parallel Trip Hammer), the head in the tier's colours
 * ({@link HammerTiersClient#headFor}).
 */
public class TripHammerVisual extends ShaftVisual<TripHammerBlockEntity> implements SimpleDynamicVisual {

    private final OrientedInstance[] heads;
    private final OrientedInstance[] grindHeads;
    private final OrientedInstance[] wheels;
    private final BlockPos[] offsets;
    private final Quaternionf facing;
    private boolean grinding;

    public TripHammerVisual(VisualizationContext context, TripHammerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        int lanes = blockEntity.laneCount();
        heads = new OrientedInstance[lanes];
        grindHeads = new OrientedInstance[lanes];
        wheels = new OrientedInstance[lanes];
        offsets = new BlockPos[lanes];
        facing = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(blockState.getValue(TripHammerBlock.HORIZONTAL_FACING)));
        for (int lane = 0; lane < lanes; lane++) {
            offsets[lane] = blockEntity.laneOffset(lane);
            heads[lane] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(HammerTiersClient.headFor(blockState)))
                .createInstance();
            grindHeads[lane] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(GrindingClient.GRINDING_HEAD))
                .createInstance();
            wheels[lane] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(GrindingClient.GRINDING_WHEEL))
                .createInstance();
            heads[lane].rotation(facing);
            grindHeads[lane].rotation(facing);
        }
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
            for (int lane = 0; lane < heads.length; lane++) {
                heads[lane].setVisible(!grinding);
                grindHeads[lane].setVisible(grinding);
                wheels[lane].setVisible(grinding);
            }
        }
        float angle = (AnimationTickHolder.getRenderTime(blockEntity.getLevel()) * blockEntity.getSpeed() * 3f / 10) % 360 / 180 * (float) Math.PI;
        for (int lane = 0; lane < heads.length; lane++) {
            BlockPos offset = offsets[lane];
            heads[lane].position(getVisualPosition())
                .translatePosition(offset.getX(), offset.getY() - drop, offset.getZ())
                .setChanged();
            if (!grinding)
                continue;
            grindHeads[lane].position(getVisualPosition())
                .translatePosition(offset.getX(), offset.getY() - drop, offset.getZ())
                .setChanged();
            wheels[lane].position(getVisualPosition())
                .translatePosition(offset.getX(), offset.getY() - drop - GrindingClient.WHEEL_DROP, offset.getZ())
                .rotation(new Quaternionf(facing).rotateZ(angle))
                .setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(heads);
        relight(grindHeads);
        relight(wheels);
    }

    @Override
    protected void _delete() {
        super._delete();
        for (int lane = 0; lane < heads.length; lane++) {
            heads[lane].delete();
            grindHeads[lane].delete();
            wheels[lane].delete();
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        for (int lane = 0; lane < heads.length; lane++) {
            consumer.accept(heads[lane]);
            consumer.accept(grindHeads[lane]);
            consumer.accept(wheels[lane]);
        }
    }
}
