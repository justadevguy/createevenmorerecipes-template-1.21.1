package com.more_recipes.even_more_recipes.kinetic.actors.client;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Create's harvester renderer with the steel blade. */
public class SteelHarvesterRenderer extends HarvesterRenderer {

    private static final Vec3 PIVOT = new Vec3(0, 6, 9);

    public SteelHarvesterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(HarvesterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
        int light, int overlay) {
        BlockState blockState = be.getBlockState();
        SuperByteBuffer superBuffer = CachedBuffers.partial(SteelActorsClient.HARVESTER_BLADE, blockState);
        transform(be.getLevel(), blockState.getValue(FACING), superBuffer, be.getAnimatedSpeed(), PIVOT);
        superBuffer.light(light).renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    /** HarvesterRenderer.renderInContraption with the steel blade. */
    public static void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffers) {
        BlockState blockState = context.state;
        Direction facing = blockState.getValue(FACING);
        SuperByteBuffer superBuffer = CachedBuffers.partial(SteelActorsClient.HARVESTER_BLADE, blockState);
        float speed = (float) (!VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
            ? context.getAnimationSpeed() : 0);
        if (context.contraption.stalled)
            speed = 0;

        superBuffer.transform(matrices.getModel());
        transform(context.world, facing, superBuffer, speed, PIVOT);

        superBuffer.light(LevelRenderer.getLightColor(renderWorld, context.localPos))
            .useLevelLight(context.world, matrices.getWorld())
            .renderInto(matrices.getViewProjection(), buffers.getBuffer(RenderType.cutoutMipped()));
    }
}
