package com.more_recipes.even_more_recipes.infrastructure.signals.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.infrastructure.signals.WarningBeaconBlock;
import com.more_recipes.even_more_recipes.infrastructure.signals.WarningBeaconBlockEntity;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the spinning lens of a lit Warning Beacon at full brightness. An unlit beacon draws nothing (its static lens is in
 * the block model), so the cost is one blockstate read per beacon in view.
 */
public class WarningBeaconRenderer implements BlockEntityRenderer<WarningBeaconBlockEntity> {

    /** Degrees per tick: one turn per 0.67 s. */
    private static final float SPIN = 12f;

    @Override
    public void render(WarningBeaconBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                       int overlay) {
        BlockState state = be.getBlockState();
        if (!state.getValue(WarningBeaconBlock.LIT) || be.getLevel() == null)
            return;
        Direction facing = state.getValue(WarningBeaconBlock.FACING);
        // The model stands on the floor (points up). Same turns as the blockstate: tilt up onto the facing, then yaw.
        float yaw = switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        float tilt = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90;
        float spin = AnimationTickHolder.getRenderTime(be.getLevel()) * SPIN % 360;
        SuperByteBuffer lens = CachedBuffers.partial(SignalsClient.lens(state.getValue(WarningBeaconBlock.COLOR)), state);
        lens.center().rotateYDegrees(-yaw).rotateXDegrees(-tilt).rotateYDegrees(spin).uncenter()
            .light(LightTexture.FULL_BRIGHT).renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }
}
