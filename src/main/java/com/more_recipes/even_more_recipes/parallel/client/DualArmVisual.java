package com.more_recipes.even_more_recipes.parallel.client;

import java.util.List;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlock;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Create's arm visual (hand A), plus hand B's arm: same pivot, its own angles, tinted red (magenta when Routed, crimson when Compressed). */
public class DualArmVisual extends ArmVisual {

    /** Tint of hand B's arm segments, so the two hands are easy to tell apart. */
    public static final int HAND_B_COLOR = 0xFF9A8A;
    /** The same on the Routed Dual Mechanical Arm: magenta. */
    public static final int ROUTED_HAND_B_COLOR = 0xF08AD8;
    /** The same on the Compressed Dual Mechanical Arm: dark crimson. */
    public static final int COMPRESSED_HAND_B_COLOR = 0xB0485E;

    public static int handBColor(BlockState state) {
        return state.getBlock() instanceof DualArmBlock arm
            ? arm.tier.pick(HAND_B_COLOR, ROUTED_HAND_B_COLOR, COMPRESSED_HAND_B_COLOR) : HAND_B_COLOR;
    }

    private final TransformedInstance lowerB, upperB, clawB, gripUpperB, gripLowerB;
    private final List<TransformedInstance> handB;
    private final boolean ceiling;

    public DualArmVisual(VisualizationContext context, ArmBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        lowerB = instance(AllPartialModels.ARM_LOWER_BODY);
        upperB = instance(AllPartialModels.ARM_UPPER_BODY);
        clawB = instance(AllPartialModels.ARM_CLAW_BASE);
        gripUpperB = instance(AllPartialModels.ARM_CLAW_GRIP_UPPER);
        gripLowerB = instance(AllPartialModels.ARM_CLAW_GRIP_LOWER);
        handB = List.of(lowerB, upperB, clawB, gripUpperB, gripLowerB);
        ceiling = blockState.getValue(ArmBlock.CEILING);
        animateB(partialTick);
    }

    private TransformedInstance instance(PartialModel model) {
        return instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(model)).createInstance();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        super.beginFrame(ctx);
        animateB(ctx.partialTick());
    }

    private void animateB(float pt) {
        if (!(blockEntity instanceof DualArmBlockEntity dual))
            return;
        DualArmBlockEntity.Hand hand = dual.handB();
        PoseStack poseStack = new PoseStack();
        var msr = TransformStack.of(poseStack);
        msr.translate(getVisualPosition());
        msr.center();
        if (ceiling)
            msr.rotateXDegrees(180);

        ArmRenderer.transformBase(msr, hand.base.getValue(pt));
        ArmRenderer.transformLowerArm(msr, hand.lower.getValue(pt) - 135);
        lowerB.setTransform(poseStack).colorRgb(handBColor(blockState)).setChanged();
        ArmRenderer.transformUpperArm(msr, hand.upper.getValue(pt) - 90);
        upperB.setTransform(poseStack).colorRgb(handBColor(blockState)).setChanged();
        ArmRenderer.transformHead(msr, hand.head.getValue(pt));
        clawB.setTransform(poseStack).setChanged();

        ItemStack item = hand.held;
        boolean hasItem = !item.isEmpty();
        boolean isBlockItem = hasItem && item.getItem() instanceof BlockItem
            && Minecraft.getInstance().getItemRenderer().getModel(item, Minecraft.getInstance().level, null, 0).isGui3d();
        for (int flip : new int[] {-1, 1}) {
            poseStack.pushPose();
            ArmRenderer.transformClawHalf(msr, hasItem, isBlockItem, flip);
            (flip > 0 ? gripLowerB : gripUpperB).setTransform(poseStack).setChanged();
            poseStack.popPose();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(handB.toArray(FlatLit[]::new));
    }

    @Override
    protected void _delete() {
        super._delete();
        handB.forEach(TransformedInstance::delete);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        handB.forEach(consumer);
    }
}
