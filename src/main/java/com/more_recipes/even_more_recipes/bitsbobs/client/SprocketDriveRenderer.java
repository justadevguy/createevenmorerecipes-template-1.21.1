package com.more_recipes.even_more_recipes.bitsbobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.bitsbobs.SprocketDriveBlockEntity;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Draws a Sprocket Chain Drive: the spinning wheel (a partial authored along Z) and, for every link it owns (the one
 * whose partner has the larger position, so each link is drawn once), two runs of vanilla chain along the straight
 * line to the partner, just outside the wheels' rims. The chain itself does not move. Create's renderer stops drawing
 * when Flywheel takes over, so the chains are drawn here either way and the visual keeps the vanilla render on.
 */
public class SprocketDriveRenderer extends SpinningPartRenderer<SprocketDriveBlockEntity> {

    private static final double RIM = 0.34;

    private final PartialModel wheel;

    public SprocketDriveRenderer(BlockEntityRendererProvider.Context context, PartialModel wheel) {
        super(context, wheel);
        this.wheel = wheel;
    }

    /** The wheel model is authored along Z; turn it to the block's axis. */
    @Override
    protected SuperByteBuffer getRotatedModel(SprocketDriveBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(wheel, state, Direction.get(AxisDirection.POSITIVE, axisOf(state)));
    }

    @Override
    protected void renderSafe(SprocketDriveBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        BlockPos from = be.getBlockPos();
        Axis rotation = axisOf(be.getBlockState());
        for (BlockPos to : be.links()) {
            if (to.asLong() <= from.asLong())
                continue;
            BlockPos diff = to.subtract(from);
            Axis along = null;
            for (Axis axis : Axis.values())
                if (axis.choose(diff.getX(), diff.getY(), diff.getZ()) != 0)
                    along = axis;
            if (along == null || along == rotation)
                continue;
            int length = Math.abs(along.choose(diff.getX(), diff.getY(), diff.getZ()));
            int sign = Integer.signum(along.choose(diff.getX(), diff.getY(), diff.getZ()));
            Axis third = null;
            for (Axis axis : Axis.values())
                if (axis != along && axis != rotation)
                    third = axis;
            BlockState chain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, along);
            for (int side = -1; side <= 1; side += 2)
                for (int cell = 0; cell < length; cell++) {
                    ms.pushPose();
                    double[] shift = new double[3];
                    shift[along.ordinal()] = sign * (cell + 0.5);
                    shift[third.ordinal()] = side * RIM;
                    ms.translate(shift[0], shift[1], shift[2]);
                    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(chain, ms, buffer, light,
                        OverlayTexture.NO_OVERLAY);
                    ms.popPose();
                }
        }
    }

    private static Axis axisOf(BlockState state) {
        return state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS);
    }

    public static void registerWheel(EntityRenderersEvent.RegisterRenderers event,
                                BlockEntityType<SprocketDriveBlockEntity> type, PartialModel wheel) {
        event.registerBlockEntityRenderer(type, context -> new SprocketDriveRenderer(context, wheel));
    }

    /** Flywheel: the wheel as a Z-authored rotating instance; the vanilla renderer stays on for the chains. */
    public static void wheelVisual(BlockEntityType<SprocketDriveBlockEntity> type, PartialModel wheel) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.ofZ(wheel))
            .skipVanillaRender(be -> false)
            .apply();
    }
}
