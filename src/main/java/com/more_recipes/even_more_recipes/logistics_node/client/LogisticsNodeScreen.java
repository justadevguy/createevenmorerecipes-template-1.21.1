package com.more_recipes.even_more_recipes.logistics_node.client;

import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodeMenu;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodePackets;
import com.simibubi.create.content.logistics.AddressEditBox;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The settings of a Logistics Node (on a chain) or a held Logistics Filter: an address box (Create's, so it autocompletes "#address" lines from clipboards in
 * the inventory or nearby) whose entries are added to a list of up to {@link AddressFilter#MAX_ADDRESSES}, an
 * allow/block toggle, and a ghost slot for a Package Filter. The list and mode are sent when the screen closes.
 */
public class LogisticsNodeScreen extends AbstractContainerScreen<LogisticsNodeMenu> {

    private static final int PANEL_HEIGHT = 140;
    private static final int ENTRY_X = 8;
    private static final int ENTRY_Y = 40;
    private static final int ENTRY_W = 98;
    private static final int ENTRY_H = 16;
    private static final int ENTRY_GAP_X = 104;
    private static final int ENTRY_GAP_Y = 18;
    private static final int REMOVE_W = 10;
    private static final int INVENTORY_H = 98;

    private static final int PANEL = 0xFF8B8B8B;
    private static final int PANEL_LIGHT = 0xFFC6C6C6;
    private static final int PANEL_DARK = 0xFF373737;
    private static final int FIELD = 0xFF2B2B2B;
    private static final int FIELD_HOVER = 0xFF3C3C3C;
    private static final int SLOT = 0xFF8B8B8B;

    private final List<String> addresses = new ArrayList<>();
    private boolean deny;
    private AddressEditBox input;
    private IconButton addButton;
    private IconButton modeButton;
    private int cost;
    private Label costLabel;

    public LogisticsNodeScreen(LogisticsNodeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = LogisticsNodeMenu.INVENTORY_Y + INVENTORY_H;
        addresses.addAll(menu.initial.addresses());
        deny = menu.initial.deny();
        cost = menu.initial.cost();
    }

    @Override
    protected void init() {
        super.init();
        int x = leftPos;
        int y = topPos;

        input = new AddressEditBox(this, font, x + 12, y + 24, 140, 10, false);
        input.setTextColor(0xFFFFFF);
        input.setMaxLength(AddressFilter.MAX_ADDRESS_LENGTH);
        addRenderableWidget(input);

        addButton = new IconButton(x + 180, y + 19, AllIcons.I_ADD);
        addButton.withCallback(this::addEntry);
        addButton.setToolTip(Component.translatable("gui.createevenmorerecipes.logistics_node.add"));
        addRenderableWidget(addButton);

        modeButton = new IconButton(x + imageWidth - 26, y + 4, deny ? AllIcons.I_BLACKLIST : AllIcons.I_WHITELIST);
        modeButton.withCallback(() -> {
            deny = !deny;
            updateModeButton();
        });
        updateModeButton();
        addRenderableWidget(modeButton);

        if (menu.initial.smart()) {
            costLabel = new Label(x + 126, y + 6, Component.empty()).withShadow();
            addRenderableWidget(costLabel);
            ScrollInput costInput = new ScrollInput(x + 122, y + 3, 64, 14)
                .withRange(0, AddressFilter.MAX_COST + 1)
                .titled(Component.translatable("gui.createevenmorerecipes.logistics_node.cost.title"))
                .addHint(Component.translatable("gui.createevenmorerecipes.logistics_node.cost.hint"))
                .format(value -> Component.translatable("gui.createevenmorerecipes.logistics_node.cost", value))
                .calling(value -> cost = value)
                .writingTo(costLabel);
            costInput.setState(cost);
            costInput.onChanged();
            addRenderableWidget(costInput);
        }

        setFocused(input);
    }

    private void updateModeButton() {
        modeButton.setIcon(deny ? AllIcons.I_BLACKLIST : AllIcons.I_WHITELIST);
        modeButton.setToolTip(Component.translatable(deny
            ? "gui.createevenmorerecipes.logistics_node.mode.deny"
            : "gui.createevenmorerecipes.logistics_node.mode.allow"));
    }

    private void addEntry() {
        String value = input.getValue().trim();
        if (value.isEmpty() || addresses.contains(value) || addresses.size() >= AddressFilter.MAX_ADDRESSES)
            return;
        addresses.add(value);
        input.setValue("");
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        input.tick();
        addButton.active = addresses.size() < AddressFilter.MAX_ADDRESSES && !input.getValue().isBlank();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (input.isFocused()) {
            if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && !input.getValue().isBlank()) {
                addEntry();
                return true;
            }
            // Typing into the box must not close the screen on the inventory key.
            if (keyCode != GLFW.GLFW_KEY_ESCAPE && input.keyPressed(keyCode, scanCode, modifiers))
                return true;
            if (keyCode != GLFW.GLFW_KEY_ESCAPE && minecraft.options.keyInventory.matches(keyCode, scanCode))
                return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = hoveredEntry(mouseX, mouseY, true);
        if (index >= 0 && button == 0) {
            addresses.remove(index);
            return true;
        }
        index = hoveredEntry(mouseX, mouseY, false);
        if (index >= 0 && button == 0) {
            // Clicking an entry's text moves it back into the box for editing.
            input.setValue(addresses.remove(index));
            setFocused(input);
            input.setFocused(true);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The list entry under the mouse (its remove "x" only, if {@code removeButton}), or -1. */
    private int hoveredEntry(double mouseX, double mouseY, boolean removeButton) {
        for (int i = 0; i < addresses.size(); i++) {
            int ex = leftPos + ENTRY_X + (i % 2) * ENTRY_GAP_X;
            int ey = topPos + ENTRY_Y + (i / 2) * ENTRY_GAP_Y;
            int left = removeButton ? ex + ENTRY_W - REMOVE_W : ex;
            int right = removeButton ? ex + ENTRY_W : ex + ENTRY_W - REMOVE_W;
            if (mouseX >= left && mouseX < right && mouseY >= ey && mouseY < ey + ENTRY_H)
                return i;
        }
        return -1;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        panel(graphics, x, y, imageWidth, PANEL_HEIGHT);
        // address box field
        graphics.fill(x + 8, y + 20, x + 156, y + 36, FIELD);

        for (int i = 0; i < AddressFilter.MAX_ADDRESSES; i++) {
            int ex = x + ENTRY_X + (i % 2) * ENTRY_GAP_X;
            int ey = y + ENTRY_Y + (i / 2) * ENTRY_GAP_Y;
            boolean used = i < addresses.size();
            boolean hovered = used && hoveredEntry(mouseX, mouseY, false) == i;
            graphics.fill(ex, ey, ex + ENTRY_W, ey + ENTRY_H, used ? (hovered ? FIELD_HOVER : FIELD) : 0xFF6B6B6B);
        }

        // ghost filter slot
        slotFrame(graphics, x + LogisticsNodeMenu.FILTER_SLOT_X - 1, y + LogisticsNodeMenu.FILTER_SLOT_Y - 1);

        if (menu.initial.smart()) {
            graphics.fill(x + 120, y + 3, x + 186, y + 17, FIELD);
            slotFrame(graphics, x + LogisticsNodeMenu.CONTENTS_SLOT_X - 1, y + LogisticsNodeMenu.FILTER_SLOT_Y - 1);
        }

        // player inventory
        int invX = x + LogisticsNodeMenu.INVENTORY_X;
        int invY = y + LogisticsNodeMenu.INVENTORY_Y;
        panel(graphics, invX, invY, 176, INVENTORY_H);
        for (int i = 2; i < menu.slots.size(); i++) {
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
        graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        graphics.drawString(font, playerInventoryTitle, LogisticsNodeMenu.INVENTORY_X + 8,
            LogisticsNodeMenu.INVENTORY_Y + 6, 0x404040, false);

        for (int i = 0; i < addresses.size(); i++) {
            int ex = ENTRY_X + (i % 2) * ENTRY_GAP_X;
            int ey = ENTRY_Y + (i / 2) * ENTRY_GAP_Y;
            String text = font.plainSubstrByWidth(addresses.get(i), ENTRY_W - REMOVE_W - 6);
            graphics.drawString(font, text, ex + 4, ey + 4, 0xFFFFFF, false);
            boolean removeHovered = hoveredEntry(mouseX, mouseY, true) == i;
            graphics.drawString(font, "x", ex + ENTRY_W - REMOVE_W + 1, ey + 4, removeHovered ? 0xFF5555 : 0xAAAAAA, false);
        }

        int labelX = LogisticsNodeMenu.FILTER_SLOT_X + 22;
        int labelY = LogisticsNodeMenu.FILTER_SLOT_Y;
        graphics.drawString(font, Component.translatable("gui.createevenmorerecipes.logistics_node.filter"), labelX, labelY, 0xFFFFFF, false);
        String filterAddress = menu.getFilter().isEmpty() ? "" : PackageItem.getAddress(menu.getFilter());
        Component filterLine = menu.getFilter().isEmpty()
            ? Component.translatable("gui.createevenmorerecipes.logistics_node.filter.empty").withStyle(ChatFormatting.GRAY)
            : filterAddress.isBlank()
                ? Component.translatable("gui.createevenmorerecipes.logistics_node.filter.no_address").withStyle(ChatFormatting.GRAY)
                : Component.literal("#" + filterAddress).withStyle(ChatFormatting.YELLOW);
        graphics.drawString(font, filterLine, labelX, labelY + 10, 0xFFFFFF, false);

        if (menu.initial.smart()) {
            int contentsX = LogisticsNodeMenu.CONTENTS_SLOT_X + 22;
            graphics.drawString(font, Component.translatable("gui.createevenmorerecipes.logistics_node.contents"), contentsX, labelY, 0xFFFFFF, false);
            Component contentsLine = menu.getContents().isEmpty()
                ? Component.translatable("gui.createevenmorerecipes.logistics_node.contents.any").withStyle(ChatFormatting.GRAY)
                : Component.literal(font.plainSubstrByWidth(menu.getContents().getHoverName().getString(), 76)).withStyle(ChatFormatting.AQUA);
            graphics.drawString(font, contentsLine, contentsX, labelY + 10, 0xFFFFFF, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (hoveredEntry(mouseX, mouseY, true) >= 0)
            graphics.renderTooltip(font, Component.translatable("gui.createevenmorerecipes.logistics_node.remove"), mouseX, mouseY);
        else if (hoveredEntry(mouseX, mouseY, false) >= 0)
            graphics.renderTooltip(font, Component.translatable("gui.createevenmorerecipes.logistics_node.edit"), mouseX, mouseY);
        else
            renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void removed() {
        // An address typed but never added still counts.
        if (!input.getValue().isBlank())
            addEntry();
        String filterAddress = menu.getFilter().isEmpty() ? "" : PackageItem.getAddress(menu.getFilter());
        AddressFilter result = AddressFilter.of(deny, addresses, filterAddress, menu.initial.smart(), menu.getContents(), cost);
        PacketDistributor.sendToServer(menu.isHeldFilter()
            ? LogisticsNodePackets.Configure.forHeld(result)
            : LogisticsNodePackets.Configure.forLink(menu.lift, menu.connection, result));
        super.removed();
    }
}
