package com.more_recipes.even_more_recipes.network.dispatch.client;

import com.more_recipes.even_more_recipes.network.dispatch.DispatchCoreMenu;
import com.more_recipes.even_more_recipes.network.dispatch.DispatchCorePackets;
import com.more_recipes.even_more_recipes.network.dispatch.DispatchGoal;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Dispatch Core's goals: 18 ghost slots (click with an item to set it, empty-handed to clear it, shift-click an
 * inventory stack to add it) each with a number box for the target count. The goals are sent when the screen closes.
 */
public class DispatchCoreScreen extends AbstractContainerScreen<DispatchCoreMenu> {

    private static final int INVENTORY_H = 98;
    private static final int PANEL = 0xFF8B8B8B;
    private static final int PANEL_LIGHT = 0xFFC6C6C6;
    private static final int PANEL_DARK = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int ACCENT = 0xFFB07CF0;

    private final EditBox[] boxes = new EditBox[DispatchGoal.MAX_GOALS];
    private boolean sent;

    public DispatchCoreScreen(DispatchCoreMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 236;
        imageHeight = DispatchCoreMenu.INVENTORY_Y + INVENTORY_H;
        inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            EditBox box = new EditBox(font, leftPos + DispatchCoreMenu.slotX(i) + 21, topPos + DispatchCoreMenu.slotY(i) + 1,
                48, 16, Component.translatable("createevenmorerecipes.dispatch_core.target"));
            box.setMaxLength(6);
            box.setFilter(text -> text.matches("\\d{0,6}"));
            int index = i;
            box.setValue(menu.targets[i] > 0 ? String.valueOf(menu.targets[i]) : "");
            box.setResponder(text -> menu.targets[index] = text.isEmpty() ? 0 : Math.min(DispatchGoal.MAX_TARGET, Integer.parseInt(text)));
            box.setTooltip(net.minecraft.client.gui.components.Tooltip.create(
                Component.translatable("createevenmorerecipes.dispatch_core.target.tooltip")));
            boxes[i] = box;
            addRenderableWidget(box);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        // A cleared slot empties its box; a freshly set one shows its default target.
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            boolean has = !menu.goalItem(i).isEmpty();
            boxes[i].visible = has;
            boxes[i].active = has;
            String shown = menu.targets[i] > 0 ? String.valueOf(menu.targets[i]) : "";
            if (!boxes[i].isFocused() && !boxes[i].getValue().equals(shown))
                boxes[i].setValue(shown);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        panel(graphics, x, y, imageWidth, DispatchCoreMenu.PANEL_HEIGHT);
        graphics.fill(x + 4, y + 4, x + 6, y + 18, ACCENT);
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++)
            slotFrame(graphics, x + DispatchCoreMenu.slotX(i) - 1, y + DispatchCoreMenu.slotY(i) - 1);

        panel(graphics, x + DispatchCoreMenu.INVENTORY_X, y + DispatchCoreMenu.INVENTORY_Y, 176, INVENTORY_H);
        for (int i = DispatchGoal.MAX_GOALS; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            slotFrame(graphics, x + slot.x - 1, y + slot.y - 1);
        }
    }

    private static void panel(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + h, PANEL_DARK);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL_LIGHT);
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, PANEL);
    }

    private static void slotFrame(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, PANEL_DARK);
        graphics.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, SLOT);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 8, 0xFFFFFF, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (hoveredSlot != null && hoveredSlot.index < DispatchGoal.MAX_GOALS && !hoveredSlot.hasItem())
            graphics.renderComponentTooltip(font, java.util.List.of(
                Component.translatable("createevenmorerecipes.dispatch_core.slot"),
                Component.translatable("createevenmorerecipes.dispatch_core.slot.hint").withStyle(ChatFormatting.GRAY)),
                mouseX, mouseY);
    }

    @Override
    public void removed() {
        if (!sent) {
            sent = true;
            PacketDistributor.sendToServer(new DispatchCorePackets.Configure(menu.pos, menu.goals()));
        }
        super.removed();
    }
}
