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

/**
 * The shaft below (when Flywheel is off) and the items being assembled, lying in a grid on top: 2×2 on the Assembly
 * Station, one row per lane on the Routed (3×4) and Compressed (3×6) ones, lane 1 at the north edge.
 */
public class AssemblyStationRenderer extends BottomShaftRenderer<AssemblyStationBlockEntity> {

    public AssemblyStationRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AssemblyStationBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        int columns = be.lanes > 1 ? be.laneSlots : Math.max(1, (int) Math.round(Math.sqrt(be.workSlots)));
        int rows = be.lanes > 1 ? be.lanes : columns;
        float cell = .88f / Math.max(columns, rows);
        float scale = .7f / Math.max(columns, rows);
        float x0 = .5f - columns * cell / 2, z0 = .5f - rows * cell / 2;
        for (int slot = 0; slot < be.workSlots; slot++) {
            ItemStack item = be.workInv.getStackInSlot(slot);
            if (item.isEmpty())
                continue;
            ms.pushPose();
            ms.translate(x0 + (slot % columns + .5) * cell, 1 + 1 / 64f, z0 + (slot / columns + .5) * cell);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, light, overlay, ms,
                buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
