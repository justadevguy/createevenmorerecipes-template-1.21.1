package com.more_recipes.even_more_recipes.workshop.meshes.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.meshes.HandSieveBlockEntity;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlock;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlockEntity;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshUpkeep;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Mesh Loom's spinning beater bar, and the items drawn on the Mesh Rack and Hand Sieve. */
public final class MeshUpkeepClient {

    public static final PartialModel BEATER = SpinningPartRenderer.partial("mesh_loom/beater");

    private MeshUpkeepClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, MeshUpkeep.LOOM.type().get(), BEATER);
        event.registerBlockEntityRenderer(MeshUpkeep.RACK_BE.get(), context -> new Rack());
        event.registerBlockEntityRenderer(MeshUpkeep.SIEVE_BE.get(), context -> new Sieve());
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(MeshUpkeep.LOOM.type().get(), BEATER);
    }

    private static void draw(ItemStack stack, BlockEntity be, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
            OverlayTexture.NO_OVERLAY, pose, buffers, be.getLevel(), 0);
    }

    /** Three hooks across, two rows, just in front of the back board. */
    private static final class Rack implements BlockEntityRenderer<MeshRackBlockEntity> {
        @Override
        public void render(MeshRackBlockEntity rack, float partialTicks, PoseStack pose, MultiBufferSource buffers,
                           int light, int overlay) {
            float turn = -rack.getBlockState().getValue(MeshRackBlock.FACING).toYRot();
            for (int slot = 0; slot < MeshRackBlockEntity.SLOTS; slot++) {
                ItemStack mesh = rack.inventory.getStackInSlot(slot);
                if (mesh.isEmpty())
                    continue;
                pose.pushPose();
                pose.translate(0.5, 0.5, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(turn));
                // Local space faces south; the board is at z = -0.375.
                pose.translate((slot % 3 - 1) * 0.31, slot < 3 ? 0.22 : -0.22, -0.3);
                pose.scale(0.32f, 0.32f, 0.32f);
                draw(mesh, rack, pose, buffers, light);
                pose.popPose();
            }
        }
    }

    /** The mesh lies flat on the frame, the material heaped on it. */
    private static final class Sieve implements BlockEntityRenderer<HandSieveBlockEntity> {
        @Override
        public void render(HandSieveBlockEntity sieve, float partialTicks, PoseStack pose, MultiBufferSource buffers,
                           int light, int overlay) {
            if (!sieve.mesh().isEmpty()) {
                pose.pushPose();
                pose.translate(0.5, 0.6, 0.5);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.scale(0.75f, 0.75f, 0.75f);
                draw(sieve.mesh(), sieve, pose, buffers, light);
                pose.popPose();
            }
            if (!sieve.material().isEmpty()) {
                pose.pushPose();
                pose.translate(0.5, 0.72, 0.5);
                pose.scale(0.8f, 0.8f, 0.8f);
                draw(sieve.material(), sieve, pose, buffers, light);
                pose.popPose();
            }
        }
    }
}
