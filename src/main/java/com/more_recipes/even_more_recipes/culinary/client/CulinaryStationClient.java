package com.more_recipes.even_more_recipes.culinary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.client.KitMachineRenderer;
import com.more_recipes.even_more_recipes.workshop.client.MachineKitClient;
import com.more_recipes.even_more_recipes.workshop.machine.kit.GeneratedMachines;
import com.more_recipes.even_more_recipes.workshop.machine.kit.KitMachineBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Culinary III: the turning spit of the Rotisserie and the skewers of the Skewer Grill (all three tiers). */
public final class CulinaryStationClient {

    private static final PartialModel SPIT = partial("rotisserie/spit");
    private static final PartialModel SKEWER = partial("skewer_grill/skewer");
    /** Height of the spit above the middle of the block, between the side posts of the "bed" shape. */
    private static final float LIFT = 4 / 16f;

    private CulinaryStationClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {
        MachineKitClient.renderer(GeneratedMachines.ROTISSERIE, RotisserieRenderer::new);
        MachineKitClient.renderer(GeneratedMachines.SKEWER_GRILL, SkewerGrillRenderer::new);
    }

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    /** Draws a part lifted above the middle, pushed along Z, turning about the X axis with the machine's speed. */
    private static void turn(PartialModel part, float z, KitMachineBlockEntity machine, PoseStack ms, MultiBufferSource buffer, int light) {
        float angle = KineticBlockEntityRenderer.getAngleForBe(machine, machine.getBlockPos(), Direction.Axis.Y);
        CachedBuffers.partial(part, machine.getBlockState())
            .translate(0, LIFT, z)
            .rotateCentered(angle, Direction.EAST)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    private static final class RotisserieRenderer extends KitMachineRenderer {

        private RotisserieRenderer(BlockEntityRendererProvider.Context context, Direction shaftSide) {
            super(context, shaftSide);
        }

        @Override
        protected void renderParts(KitMachineBlockEntity machine, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                                   int overlay) {
            turn(SPIT, 0, machine, ms, buffer, light);
        }
    }

    private static final class SkewerGrillRenderer extends KitMachineRenderer {

        private SkewerGrillRenderer(BlockEntityRendererProvider.Context context, Direction shaftSide) {
            super(context, shaftSide);
        }

        @Override
        protected void renderParts(KitMachineBlockEntity machine, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                                   int overlay) {
            turn(SKEWER, -5 / 16f, machine, ms, buffer, light);
            turn(SKEWER, 5 / 16f, machine, ms, buffer, light);
        }
    }
}
