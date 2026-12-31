package com.more_recipes.even_more_recipes.supply.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Draws a fluid stand-in as a square of its fluid's still texture, in its tint. */
public class FluidStockRenderer extends BlockEntityWithoutLevelRenderer {

    public static final FluidStockRenderer INSTANCE = new FluidStockRenderer();

    private FluidStockRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int light, int overlay) {
        FluidStack fluid = FluidStock.fluid(stack);
        if (fluid.isEmpty())
            return;
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(look.getStillTexture(fluid));
        int tint = look.getTintColor(fluid) | 0xFF000000;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose pose = poseStack.last();
        float min = 2 / 16f;
        float max = 14 / 16f;
        vertex(buffer, pose, min, min, sprite.getU0(), sprite.getV1(), tint, light, overlay);
        vertex(buffer, pose, max, min, sprite.getU1(), sprite.getV1(), tint, light, overlay);
        vertex(buffer, pose, max, max, sprite.getU1(), sprite.getV0(), tint, light, overlay);
        vertex(buffer, pose, min, max, sprite.getU0(), sprite.getV0(), tint, light, overlay);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int color,
                               int light, int overlay) {
        buffer.addVertex(pose, x, y, 0.5f).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light)
            .setNormal(pose, 0, 0, 1);
    }
}
