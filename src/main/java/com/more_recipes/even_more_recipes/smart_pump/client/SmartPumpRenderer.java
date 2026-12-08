package com.more_recipes.even_more_recipes.smart_pump.client;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpBlockEntity;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpGeometry;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidPartials;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Smart Mechanical Pump's renderer: Create's pump cog (a tier's recoloured one when {@code partials} is set, used
 * when Flywheel is off), the filter / Stock Demand value boxes, and the live mB/t label on the two display plates.
 */
public class SmartPumpRenderer extends PumpRenderer {

    private static final int AMBER = 0xF2C14E, GREY = 0x9A9A9A, RED = 0xE04040;
    /** The label is skipped beyond this camera distance (blocks). */
    private static final double LABEL_RANGE_SQR = 16 * 16;
    /** Text height budget (voxels) and width budget (voxels) of a plate; the Font line is 8 px tall. */
    private static final float MAX_HEIGHT_VOXELS = 1.6f, MAX_WIDTH_VOXELS = 9.5f;
    private static final float TEXT_HEIGHT = 8f;

    @Nullable
    private final TieredFluidPartials partials;
    private final Font font;

    public SmartPumpRenderer(BlockEntityRendererProvider.Context context, @Nullable TieredFluidPartials partials) {
        super(context);
        this.partials = partials;
        this.font = context.getFont();
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PumpBlockEntity be, BlockState state) {
        if (partials == null)
            return super.getRotatedModel(be, state);
        return CachedBuffers.partialFacing(partials.pumpCog, state);
    }

    @Override
    protected void renderSafe(PumpBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        // Before super: KineticBlockEntityRenderer returns early while Flywheel is active, which would skip anything after.
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        if (be instanceof SmartPumpBlockEntity smart && be.getBlockState().hasProperty(PumpBlock.FACING))
            renderLabels(smart, ms, buffer);
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
    }

    private void renderLabels(SmartPumpBlockEntity be, PoseStack ms, MultiBufferSource buffer) {
        if (be.getLevel() == null || be.isRemoved())
            return;
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (SableCompat.distanceSqr(be.getLevel(), camera, Vec3.atCenterOf(be.getBlockPos())) > LABEL_RANGE_SQR)
            return;

        Component text;
        int color;
        if (!be.isPumping()) {
            text = Component.translatable("createevenmorerecipes.smart_pump.label.stopped");
            color = RED;
        } else {
            int rate = be.getDisplayedRate();
            text = Component.translatable("createevenmorerecipes.smart_pump.rate", rate);
            color = rate > 0 ? AMBER : GREY;
        }
        int argb = 0xFF000000 | color;

        float width = font.width(text);
        if (width <= 0)
            return;
        // Fit the plate: 1.6 voxels tall, at most 9.5 voxels wide (voxel = 1/16 block).
        float scale = Math.min(MAX_HEIGHT_VOXELS / TEXT_HEIGHT, MAX_WIDTH_VOXELS / width) / 16f;

        Direction facing = be.getBlockState().getValue(PumpBlock.FACING);
        Quaternionf modelRotation = SmartPumpGeometry.rotation(facing);

        for (int i = 0; i < SmartPumpGeometry.LABEL_SIDES.length; i++) {
            Vec3 point = SmartPumpGeometry.LABEL_POINTS[i];
            ms.pushPose();
            // Block centre, then into model space (the same rotation as the blockstate), then to the plate point.
            ms.translate(.5, .5, .5);
            ms.mulPose(modelRotation);
            ms.translate(point.x / 16 - .5, point.y / 16 - .5, point.z / 16 - .5);
            ms.mulPose(textFacing(SmartPumpGeometry.LABEL_SIDES[i]));
            // Font space is x right, y down, front towards +z: flip y, then centre the string on the point.
            ms.scale(scale, -scale, scale);
            font.drawInBatch(text, -width / 2f, -TEXT_HEIGHT / 2f, argb, false, ms.last().pose(), buffer,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
            ms.popPose();
        }
    }

    /**
     * Rotation taking the text's frame (right +x, up +y, front +z) to: front = the plate's outward side, up = model +y
     * (across the plate's short axis), right = up x front (along model z), so the text runs along the plate's long
     * axis and reads left to right for a viewer standing outside it (west plate: right = +z; east plate: right = -z).
     */
    private static Quaternionf textFacing(Direction side) {
        Vector3f front = new Vector3f(side.getStepX(), side.getStepY(), side.getStepZ());
        Vector3f up = new Vector3f(0, 1, 0);
        Vector3f right = up.cross(front, new Vector3f());
        return new Quaternionf().setFromNormalized(new Matrix3f(right, up, front));
    }
}
