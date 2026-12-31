package com.more_recipes.even_more_recipes.culinary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.culinary.pantry.FoodDisplayCaseBlockEntity;
import com.more_recipes.even_more_recipes.culinary.pantry.Pantry;
import com.more_recipes.even_more_recipes.culinary.pantry.PantryCabinetMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** Client side of the Pantry: the cabinet's screen (plain fills, no texture) and the Display Case's renderer. */
public final class PantryClient {

    private PantryClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PantryClient::registerScreens);
        modEventBus.addListener(PantryClient::registerRenderers);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Pantry.PANTRY_CABINET_MENU.get(), PantryScreen::new);
        event.register(com.more_recipes.even_more_recipes.culinary2.industrial.Industrial.REFRIGERATOR_MENU.get(), PantryScreen::new); // Culinary II chat 6
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Pantry.FOOD_DISPLAY_CASE_BE.get(), context -> new DisplayCaseRenderer());
    }

    /** The Pantry Cabinet GUI. */
    public static class PantryScreen extends AbstractContainerScreen<PantryCabinetMenu> {

        public PantryScreen(PantryCabinetMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title);
            imageWidth = PantryCabinetMenu.WIDTH;
            imageHeight = menu.height();
            titleLabelY = 6;
            inventoryLabelY = menu.invY() - 11;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            renderTooltip(g, mouseX, mouseY);
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            int x = leftPos, y = topPos;
            g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
            g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFD9C7A0);
            g.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, 0xFFFFF3D6);
            g.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, 0xFFFFF3D6);
            g.fill(x + 1, y + imageHeight - 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF7A6A48);
            g.fill(x + imageWidth - 2, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF7A6A48);
            for (Slot slot : menu.slots) {
                int sx = x + slot.x, sy = y + slot.y;
                g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF4A3F2A);
                g.fill(sx, sy, sx + 17, sy + 17, 0xFFFFF3D6);
                g.fill(sx, sy, sx + 16, sy + 16, 0xFF9C8E6B);
            }
        }
    }

    /** Draws the case's four foods lying on the plate, two by two. */
    private static class DisplayCaseRenderer implements BlockEntityRenderer<FoodDisplayCaseBlockEntity> {

        @Override
        public void render(FoodDisplayCaseBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < FoodDisplayCaseBlockEntity.SLOTS; i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty())
                    continue;
                pose.pushPose();
                pose.translate(i % 2 == 0 ? 0.28 : 0.72, 0.3, i < 2 ? 0.28 : 0.72);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.mulPose(Axis.ZP.rotationDegrees(i * 37 + 12));
                pose.scale(0.42f, 0.42f, 0.42f);
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffer,
                    be.getLevel(), (int) be.getBlockPos().asLong() + i);
                pose.popPose();
            }
        }
    }
}
