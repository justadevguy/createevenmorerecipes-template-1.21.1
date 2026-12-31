package com.more_recipes.even_more_recipes.culinary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.culinary.boba.Boba;
import com.more_recipes.even_more_recipes.culinary.parlour.Parlour;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.more_recipes.even_more_recipes.culinary.parlour.ShelfBlockEntity;
import com.more_recipes.even_more_recipes.culinary.parlour.SundaeCounterBlock;
import com.more_recipes.even_more_recipes.culinary.parlour.VendingMachineBlock;
import com.more_recipes.even_more_recipes.culinary.parlour.VendingMachineBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** Draws what the Sundae Counter, Dessert Display Case, Candy Jar and Vending Machine hold. */
public final class ParlourClient {

    private ParlourClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ParlourClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Parlour.SHELF_BE.get(), context -> new ShelfRenderer());
        event.registerBlockEntityRenderer(Parlour.VENDING_BE.get(), context -> new VendingRenderer());
        event.registerBlockEntityRenderer(Boba.CUP_SEALER.type(), ShaftRenderer::new);
    }

    /** One item centred at x, y, z (block units), turned {@code yaw} degrees; {@code flat} lays it down. */
    private static void draw(BlockEntity be, ItemStack stack, PoseStack pose, MultiBufferSource buffer, int light, int overlay,
                             double x, double y, double z, float yaw, float scale, boolean flat) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        if (flat)
            pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffer,
            be.getLevel(), (int) be.getBlockPos().asLong());
        pose.popPose();
    }

    private static class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {

        @Override
        public void render(ShelfBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            IItemHandler inv = be.handler();
            if (be.getBlockState().is(Parlour.SUNDAE_COUNTER.get())
                || be.getBlockState().is(Boba.MILK_TEA_BAR.get()))
                counter(be, inv, pose, buffer, light, overlay);
            else if (be.getBlockState().is(Parlour.CANDY_JAR.get()))
                jar(be, inv, pose, buffer, light, overlay);
            else
                for (int i = 0; i < inv.getSlots(); i++)
                    if (!inv.getStackInSlot(i).isEmpty())
                        draw(be, inv.getStackInSlot(i), pose, buffer, light, overlay, i % 2 == 0 ? 0.31 : 0.69,
                            i < 4 ? 0.22 : 0.66, i % 4 < 2 ? 0.31 : 0.69, i * 37 + 12, 0.34f, true);
        }

        /** The vessel on the counter, scoops heaped above it, toppings above those. */
        private void counter(ShelfBlockEntity be, IItemHandler inv, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty())
                    continue;
                if (i == 0)
                    draw(be, stack, pose, buffer, light, overlay, 0.5, 0.92, 0.5, 0, 0.5f, false);
                else if (i < SundaeCounterBlock.TOPPING_SLOT)
                    draw(be, stack, pose, buffer, light, overlay, 0.3 + 0.2 * (i - 1), 1.14, 0.5 + 0.02 * i, 0, 0.32f, false);
                else
                    draw(be, stack, pose, buffer, light, overlay, 0.3 + 0.2 * (i - 4), 1.34, 0.48 - 0.02 * i, 0, 0.22f, false);
            }
        }

        /** Up to twelve sweets, one for every sixteen held. */
        private void jar(ShelfBlockEntity be, IItemHandler inv, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            int total = 0;
            ItemStack sweet = ItemStack.EMPTY;
            for (int i = 0; i < inv.getSlots(); i++)
                if (!inv.getStackInSlot(i).isEmpty()) {
                    sweet = inv.getStackInSlot(i);
                    total += sweet.getCount();
                }
            int shown = Math.min(12, (total + 15) / 16);
            for (int i = 0; i < shown; i++)
                draw(be, sweet, pose, buffer, light, overlay, i % 2 == 0 ? 0.42 : 0.58, 0.1 + 0.1 * (i / 2),
                    i % 4 < 2 ? 0.44 : 0.56, i * 67, 0.24f, true);
        }
    }

    private static class VendingRenderer implements BlockEntityRenderer<VendingMachineBlockEntity> {

        @Override
        public void render(VendingMachineBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            float yaw = 180 - be.getBlockState().getValue(VendingMachineBlock.FACING).toYRot();
            // The machine's own cell is solid: light the front with the block in front of it
            int front = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(),
                be.getBlockPos().relative(be.getBlockState().getValue(VendingMachineBlock.FACING)));
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            for (int i = 0; i < VendingMachineBlockEntity.SELECTIONS; i++) {
                ItemStack stack = be.stock().getStackInSlot(i);
                // Seen from the front (facing north before the turn) the viewer's left is +x
                if (!stack.isEmpty())
                    draw(be, stack, pose, buffer, front, overlay, i % 2 == 0 ? 0.22 : -0.22, i < 2 ? 0.72 : 0.3, -0.515, 180,
                        0.34f, false);
            }
            pose.popPose();
        }
    }
}
