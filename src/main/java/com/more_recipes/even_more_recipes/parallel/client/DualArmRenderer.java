package com.more_recipes.even_more_recipes.parallel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's arm renderer (hand A), plus hand B: its held item always, and its arm when Flywheel is off (with Flywheel,
 * {@link DualArmVisual} draws the arm).
 */
public class DualArmRenderer extends ArmRenderer {

    public DualArmRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(ArmBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, pt, ms, buffer, light, overlay);
        if (!(be instanceof DualArmBlockEntity dual))
            return;
        DualArmBlockEntity.Hand hand = dual.handB();
        ItemStack item = hand.held;
        boolean hasItem = !item.isEmpty();
        boolean flywheel = VisualizationManager.supportsVisualization(be.getLevel());
        if (flywheel && !hasItem)
            return;

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = itemRenderer.getModel(item, be.getLevel(), null, 0);
        boolean isBlockItem = hasItem && item.getItem() instanceof BlockItem && model.isGui3d();
        BlockState state = be.getBlockState();
        VertexConsumer solid = buffer.getBuffer(RenderType.solid());

        PoseStack local = new PoseStack();
        var msr = TransformStack.of(local);
        msr.center();
        if (state.getValue(ArmBlock.CEILING))
            msr.rotateXDegrees(180);

        transformBase(msr, hand.base.getValue(pt));
        transformLowerArm(msr, hand.lower.getValue(pt) - 135);
        if (!flywheel)
            CachedBuffers.partial(AllPartialModels.ARM_LOWER_BODY, state).light(light).color(DualArmVisual.handBColor(state))
                .transform(local).renderInto(ms, solid);
        transformUpperArm(msr, hand.upper.getValue(pt) - 90);
        if (!flywheel)
            CachedBuffers.partial(AllPartialModels.ARM_UPPER_BODY, state).light(light).color(DualArmVisual.handBColor(state))
                .transform(local).renderInto(ms, solid);
        transformHead(msr, hand.head.getValue(pt));
        if (!flywheel) {
            CachedBuffers.partial(AllPartialModels.ARM_CLAW_BASE, state).light(light).transform(local).renderInto(ms, solid);
            for (int flip : new int[] {-1, 1}) {
                local.pushPose();
                transformClawHalf(msr, hasItem, isBlockItem, flip);
                CachedBuffers.partial(flip > 0 ? AllPartialModels.ARM_CLAW_GRIP_LOWER : AllPartialModels.ARM_CLAW_GRIP_UPPER, state)
                    .light(light).transform(local).renderInto(ms, solid);
                local.popPose();
            }
        }

        if (hasItem) {
            ms.pushPose();
            float scale = isBlockItem ? .5f : .625f;
            msr.rotateXDegrees(90);
            local.translate(0, isBlockItem ? -9 / 16f : -10 / 16f, 0);
            local.scale(scale, scale, scale);
            ms.last().pose().mul(local.last().pose());
            itemRenderer.render(item, ItemDisplayContext.FIXED, false, ms, buffer, light, overlay, model);
            ms.popPose();
        }
    }
}
