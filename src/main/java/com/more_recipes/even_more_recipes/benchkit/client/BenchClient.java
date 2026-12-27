package com.more_recipes.even_more_recipes.benchkit.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.benchkit.BenchBlockEntity;
import com.more_recipes.even_more_recipes.benchkit.BenchKit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The laid ingredients, flat on the bench top. */
public final class BenchClient {

    private BenchClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> BenchKit.benches().forEach(bench ->
            event.registerBlockEntityRenderer(bench.type(), context -> new Renderer())));
    }

    private static class Renderer implements BlockEntityRenderer<BenchBlockEntity> {
        @Override
        public void render(BenchBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            List<ItemStack> items = be.items();
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).isEmpty())
                    continue;
                pose.pushPose();
                pose.translate(i % 2 == 0 ? 0.3 : 0.7, 0.89 + i * 0.002, i < 2 ? 0.3 : 0.7);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.scale(0.35f, 0.35f, 0.35f);
                Minecraft.getInstance().getItemRenderer().renderStatic(items.get(i), ItemDisplayContext.FIXED, light, overlay, pose,
                    buffer, be.getLevel(), (int) be.getBlockPos().asLong());
                pose.popPose();
            }
        }
    }
}
