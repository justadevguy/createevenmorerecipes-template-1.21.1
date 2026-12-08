package com.more_recipes.even_more_recipes.millworks.storage.client;

import com.more_recipes.even_more_recipes.millworks.storage.PostboxMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The Postbox GUI, drawn with plain fills (no texture): outgoing row, address slot, incoming rows. */
public class PostboxScreen extends AbstractContainerScreen<PostboxMenu> {

    public PostboxScreen(PostboxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PostboxMenu.WIDTH;
        imageHeight = PostboxMenu.HEIGHT;
        titleLabelY = 6;
        inventoryLabelY = PostboxMenu.INV_Y - 11;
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
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFC6C6C6);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 1, y + imageHeight - 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + imageWidth - 2, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x, sy = y + slot.y;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            g.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(font, Component.translatable("createevenmorerecipes.millworks.postbox.outgoing"), 8, PostboxMenu.LABEL_OUT_Y, 0x404040, false);
        g.drawString(font, Component.translatable("createevenmorerecipes.millworks.postbox.address"), 30, PostboxMenu.ADDRESS_Y + 4, 0x404040, false);
        g.drawString(font, Component.translatable("createevenmorerecipes.millworks.postbox.incoming"), 8, PostboxMenu.IN_LABEL_Y, 0x404040, false);
    }
}
