package com.more_recipes.even_more_recipes.fluids.loading.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArmBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/**
 * Draws the loading arm's swinging boom on top of the post. The partial points SOUTH from a pivot at the middle of the block
 * above the tank; it is turned to FACING and pitched from folded up (idle) to lowered over the carriage (working).
 */
public class FluidLoadingArmRenderer extends SafeBlockEntityRenderer<FluidLoadingArmBlockEntity> {

    /** Pitch in degrees about the pivot: negative raises the nose of the boom. */
    private static final float IDLE_PITCH = -55;
    private static final float WORKING_PITCH = 25;
    /** The boom is stretched along its length so its tip reaches the carriage. */
    private static final float STRETCH = 1.6f;

    public FluidLoadingArmRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected void renderSafe(FluidLoadingArmBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        Direction facing = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        float swing = be.swing.getValue(partialTicks);
        float pitch = IDLE_PITCH + (WORKING_PITCH - IDLE_PITCH) * swing;
        ms.pushPose();
        ms.translate(.5, 1.5, .5);
        ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
        ms.mulPose(Axis.XP.rotationDegrees(pitch));
        ms.scale(1, 1, STRETCH);
        ms.translate(-.5, -.5, -.5);
        CachedBuffers.partial(SteelCClient.ARM, be.getBlockState()).light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
        ms.popPose();
    }
}
