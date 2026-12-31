package com.more_recipes.even_more_recipes.storagekit.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.storagekit.StorageBlockEntity;
import com.more_recipes.even_more_recipes.storagekit.StorageSpec;
import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.math.Axis;

/** The items of a {@link StorageBlockEntity} in columns and rows, where its look puts them. */
public class StorageRenderer implements BlockEntityRenderer<StorageBlockEntity> {

    private static final int VIEW_DISTANCE = 32;

    public StorageRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    @Override
    public void render(StorageBlockEntity store, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        StorageSpec spec = store.spec();
        List<ItemStack> stacks = store.shown();
        if (stacks.isEmpty() || store.getLevel() == null)
            return;
        Direction facing = store.getBlockState().getValue(HorizontalFacingBlock.FACING);
        boolean top = spec.look() == StorageSpec.Look.PLINTH, front = spec.look() == StorageSpec.Look.CRATE;
        // on the front and on top the light is that of the air there, not of the block itself
        int shine = front ? LevelRenderer.getLightColor(store.getLevel(), store.getBlockPos().relative(facing)) : light;
        double cell = 0.75 / Math.max(spec.columns(), spec.rows());
        float size = (float) (top ? cell * 1.1 : cell * 0.9);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot())); // the model looks north, along -Z
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty())
                continue;
            double across = (spec.columns() - 1) / 2.0 - i % spec.columns(), down = i / spec.columns() - (spec.rows() - 1) / 2.0;
            pose.pushPose();
            if (top)
                pose.translate(across * cell, 0.5 + size * 0.5, down * cell);
            else
                pose.translate(across * cell, -down * cell, front ? -0.51 : spec.look() == StorageSpec.Look.SHELF ? -0.33 : 0.05); // a shelf's boards hide what stands further back
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.scale(size, size, front ? 0.02f : size);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, front ? ItemDisplayContext.GUI : ItemDisplayContext.FIXED, shine, overlay,
                pose, buffer, store.getLevel(), i);
            pose.popPose();
        }
        pose.popPose();
    }
}
