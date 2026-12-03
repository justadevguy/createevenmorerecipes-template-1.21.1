package com.more_recipes.even_more_recipes.parallel.client;

import static com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

import java.util.function.Consumer;

import org.joml.Quaternionf;

import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Create's deployer visual for the middle lane, plus a pole and hand at each side lane that follow it. */
public class ParallelDeployerVisual extends DeployerVisual {

    private final Vec3[] sides;
    private final OrientedInstance[] sidePoles;
    private final OrientedInstance[] sideHands;
    private PartialModel sideHandPose;

    public ParallelDeployerVisual(VisualizationContext context, DeployerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        Vec3[] lanes = ParallelPartials.laneOffsets(blockState);
        sides = new Vec3[] {lanes[0], lanes[2]};
        sidePoles = new OrientedInstance[sides.length];
        sideHands = new OrientedInstance[sides.length];
        sideHandPose = blockEntity.getHandPose();

        Direction facing = blockState.getValue(FACING);
        boolean rotatePole = blockState.getValue(AXIS_ALONG_FIRST_COORDINATE) ^ facing.getAxis() == Direction.Axis.Z;
        Quaternionf handRot = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing));
        handRot.mul(Axis.XP.rotationDegrees(facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0));
        Quaternionf poleRot = new Quaternionf(handRot).mul(Axis.ZP.rotationDegrees(rotatePole ? 90 : 0));

        for (int i = 0; i < sides.length; i++) {
            sidePoles[i] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(AllPartialModels.DEPLOYER_POLE))
                .createInstance();
            sideHands[i] = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(sideHandPose))
                .createInstance();
            sidePoles[i].rotation(poleRot).setChanged();
            sideHands[i].rotation(handRot).setChanged();
        }
        moveSides(partialTick);
    }

    @Override
    public void tick(TickableVisual.Context context) {
        super.tick(context);
        PartialModel pose = blockEntity.getHandPose();
        if (pose != sideHandPose) {
            sideHandPose = pose;
            for (OrientedInstance hand : sideHands)
                instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(pose)).stealInstance(hand);
        }
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        super.beginFrame(ctx);
        moveSides(ctx.partialTick());
    }

    private void moveSides(float pt) {
        Vec3 extension = Vec3.atLowerCornerOf(blockState.getValue(FACING).getNormal()).scale(blockEntity.getHandOffset(pt));
        BlockPos base = getVisualPosition();
        for (int i = 0; i < sides.length; i++) {
            float x = (float) (base.getX() + sides[i].x + extension.x);
            float y = (float) (base.getY() + sides[i].y + extension.y);
            float z = (float) (base.getZ() + sides[i].z + extension.z);
            sidePoles[i].position(x, y, z).setChanged();
            sideHands[i].position(x, y, z).setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(sidePoles);
        relight(sideHands);
    }

    @Override
    protected void _delete() {
        super._delete();
        for (int i = 0; i < sides.length; i++) {
            sidePoles[i].delete();
            sideHands[i].delete();
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        for (int i = 0; i < sides.length; i++) {
            consumer.accept(sidePoles[i]);
            consumer.accept(sideHands[i]);
        }
    }
}
