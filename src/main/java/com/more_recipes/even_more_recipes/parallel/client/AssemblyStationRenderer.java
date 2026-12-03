package com.more_recipes.even_more_recipes.parallel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.parallel.assembly.AssemblyStationBlockEntity;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The shaft below (when Flywheel is off) and the items being assembled, lying in a 2×2 grid on top. */
public class AssemblyStationRenderer extends BottomShaftRenderer<AssemblyStationBlockEntity> {

    public AssemblyStationRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AssemblyStationBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        for (int slot = 0; slot < AssemblyStationBlockEntity.WORK_SLOTS; slot++) {
            ItemStack item = be.workInv.getStackInSlot(slot);
            if (item.isEmpty())
                continue;
            ms.pushPose();
            ms.translate(slot % 2 == 0 ? .28 : .72, 1 + 1 / 64f, slot / 2 == 0 ? .28 : .72);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.scale(.35f, .35f, .35f);
            Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, light, overlay, ms,
                buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
