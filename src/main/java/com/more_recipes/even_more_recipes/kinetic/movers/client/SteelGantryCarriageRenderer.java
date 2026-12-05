package com.more_recipes.even_more_recipes.kinetic.movers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelGantryCarriageBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

/** Create's {@code GantryCarriageRenderer} (the Flywheel-off path) with the steel pinion, turning twice as fast. */
public class SteelGantryCarriageRenderer extends KineticBlockEntityRenderer<SteelGantryCarriageBlockEntity> {

    public SteelGantryCarriageRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SteelGantryCarriageBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        BlockState state = be.getBlockState();
        Direction facing = state.getValue(GantryCarriageBlock.FACING);
        boolean alongFirst = state.getValue(GantryCarriageBlock.AXIS_ALONG_FIRST_COORDINATE);
        Axis rotationAxis = getRotationAxisOf(be);
        BlockPos visualPos = facing.getAxisDirection() == AxisDirection.POSITIVE ? be.getBlockPos()
            : be.getBlockPos().relative(facing.getOpposite());
        float angle = GantryCarriageRenderer.getAngleForBE(be, visualPos, rotationAxis)
            * rotationMultiplier(SteelGantryCarriageVisual.gantryAxis(rotationAxis, facing), facing)
            * SteelMovers.SPEED_MULTIPLIER;

        SuperByteBuffer cogs = CachedBuffers.partial(SteelMoversClient.STEEL_GANTRY_COGS, state);
        cogs.center()
            .rotateYDegrees(AngleHelper.horizontalAngle(facing))
            .rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
            .rotateYDegrees(alongFirst ^ facing.getAxis() == Axis.X ? 0 : 90)
            .translate(0, -9 / 16f, 0)
            .rotateXDegrees(-angle)
            .translate(0, 9 / 16f, 0)
            .uncenter();
        cogs.light(light).renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    /** Create's direction fix for the pinion's turn (package-private in Create's visual). */
    static float rotationMultiplier(Axis gantryAxis, Direction facing) {
        if (gantryAxis == Axis.X && facing == Direction.UP)
            return -1;
        if (gantryAxis == Axis.Y && (facing == Direction.NORTH || facing == Direction.EAST))
            return -1;
        return 1;
    }

    @Override
    protected BlockState getRenderedBlockState(SteelGantryCarriageBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
