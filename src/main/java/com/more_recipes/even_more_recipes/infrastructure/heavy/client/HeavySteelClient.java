package com.more_recipes.even_more_recipes.infrastructure.heavy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.infrastructure.heavy.BlastDoorBlock;
import com.more_recipes.even_more_recipes.infrastructure.heavy.BlastDoorBlockEntity;
import com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Blast Door's slide: while MOVING the nine parts draw nothing and this renderer draws the two halves (each 1.5 blocks
 * wide, three rows of strips) sliding sideways into the wall. Idle doors are plain blockstate models. The model is authored
 * facing NORTH around the controller block: the viewer's left half (x 8..32) moves toward +X, the right half toward -X.
 */
public final class HeavySteelClient {

    private static final PartialModel[] LEFT = halves("l");
    private static final PartialModel[] RIGHT = halves("r");
    /** How far each half slides at the end: its own width (1.5 blocks), so it ends inside the wall. */
    private static final float TRAVEL = 1.5f;

    private HeavySteelClient() {}

    private static PartialModel[] halves(String side) {
        PartialModel[] models = new PartialModel[3];
        for (int row = 0; row < 3; row++)
            models[row] = PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID,
                "block/blast_door/half_" + side + "_r" + row));
        return models;
    }

    /** From {@code InfrastructureClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HeavySteelClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HeavySteel.BLAST_DOOR_BE.get(), BlastDoorRenderer::new);
    }

    public static class BlastDoorRenderer extends SafeBlockEntityRenderer<BlastDoorBlockEntity> {

        public BlastDoorRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        public AABB getRenderBoundingBox(BlastDoorBlockEntity be) {
            return new AABB(be.getBlockPos()).inflate(4, 3, 4);
        }

        @Override
        protected void renderSafe(BlastDoorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            BlockState state = be.getBlockState();
            if (!state.getValue(BlastDoorBlock.MOVING))
                return;
            Direction facing = state.getValue(BlastDoorBlock.FACING);
            float slide = be.visualProgress(partialTicks) * TRAVEL;
            var consumer = buffer.getBuffer(RenderType.cutout());
            ms.pushPose();
            ms.translate(.5, .5, .5);
            ms.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
            ms.translate(-.5, -.5, -.5);
            for (int row = 0; row < 3; row++) {
                CachedBuffers.partial(LEFT[row], state).translate(slide, row, 0).light(light).renderInto(ms, consumer);
                CachedBuffers.partial(RIGHT[row], state).translate(-slide, row, 0).light(light).renderInto(ms, consumer);
            }
            ms.popPose();
        }
    }
}
