package com.more_recipes.even_more_recipes.logistics_node.client;

import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodeMenu;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodePackets;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.RoutePackets;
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
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The settings of a Logistics Node (on a chain), a held Logistics Filter, or one route of a Routed machine: an address box (Create's, so it autocompletes "#address" lines from clipboards in
 * the inventory or nearby) whose entries are added to a list of up to {@link AddressFilter#MAX_ADDRESSES}, an
 * allow/block toggle, and a ghost slot for a Package Filter (clicking a Logistics Filter into it copies all its
 * settings). The list and mode are sent when the screen closes.
 * <p>
 * For a machine route, the title row has arrows to the machine's other routes instead of the title, and a row below
 * the filter holds the "send output to" address.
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
    private final int panelHeight;
    private AddressEditBox input;
    /** Machine routes with an output address only. */
    private AddressEditBox output;
    /** Set once the result has been sent, so switching routes doesn't send it twice. */
    private boolean sent;
    private IconButton addButton;
    private IconButton modeButton;
    private int cost;
    private boolean invert;
    private IconButton invertButton;
    private Label costLabel;

    public LogisticsNodeScreen(LogisticsNodeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 220;
        imageHeight = menu.inventoryY() + INVENTORY_H;
        panelHeight = PANEL_HEIGHT + menu.inventoryY() - LogisticsNodeMenu.INVENTORY_Y;
        addresses.addAll(menu.initial.addresses());
        deny = menu.initial.deny();
        cost = menu.initial.cost();
        invert = menu.initial.invert();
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

        if (menu.initial.isSwitch() && menu.machine == null) {
            invertButton = new IconButton(x + imageWidth - 48, y + 4, AllIcons.I_PLAY);
            invertButton.withCallback(() -> {
                invert = !invert;
                updateInvertButton();
            });
            updateInvertButton();
            addRenderableWidget(invertButton);
        }

        if (menu.machine != null) {
            LogisticsNodeMenu.MachineRoute machine = menu.machine;
            IconButton previous = new IconButton(x + 4, y + 2, AllIcons.I_MTD_LEFT);
            previous.withCallback(() -> switchRoute(machine.index() - 1));
            IconButton next = new IconButton(x + imageWidth - 48, y + 2, AllIcons.I_MTD_RIGHT);
            next.withCallback(() -> switchRoute(machine.index() + 1));
            previous.active = next.active = machine.count() > 1;
            addRenderableWidget(previous);
            addRenderableWidget(next);
            if (machine.hasOutput()) {
                output = new AddressEditBox(this, font, x + OUTPUT_X + 4, y + PANEL_HEIGHT + 6, 210 - OUTPUT_X - 8, 10, false);
                output.setTextColor(0xFFFFFF);
                output.setMaxLength(AddressFilter.MAX_ADDRESS_LENGTH);
                output.setValue(machine.route().output());
                addRenderableWidget(output);
            }
        }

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

    private static final int OUTPUT_X = 60;

    /** Saves this route and opens another of the same machine. */
    private void switchRoute(int index) {
        LogisticsNodeMenu.MachineRoute machine = menu.machine;
        if (machine == null)
            return;
        send();
        PacketDistributor.sendToServer(new RoutePackets.Open(machine.pos(), index));
    }

    private void updateInvertButton() {
        invertButton.setIcon(invert ? AllIcons.I_PAUSE : AllIcons.I_PLAY);
        invertButton.setToolTip(Component.translatable(invert
            ? "gui.createevenmorerecipes.logistics_node.switch.unpowered"
            : "gui.createevenmorerecipes.logistics_node.switch.powered"));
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
        if (output != null)
            output.tick();
        addButton.active = addresses.size() < AddressFilter.MAX_ADDRESSES && !input.getValue().isBlank();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (output != null && output.isFocused()) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE && output.keyPressed(keyCode, scanCode, modifiers))
                return true;
            if (keyCode != GLFW.GLFW_KEY_ESCAPE && minecraft.options.keyInventory.matches(keyCode, scanCode))
                return true;
        }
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
        // A Logistics Filter clicked into the ghost slot copies its list and mode too (the menu copies its filter).
        if (hoveredSlot != null && hoveredSlot == menu.slots.getFirst() && menu.getCarried().is(LogisticsNodes.FILTER.get())) {
            AddressFilter copied = AddressFilter.of(menu.getCarried());
            addresses.clear();
            addresses.addAll(copied.addresses());
            deny = copied.deny();
            updateModeButton();
        }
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

        panel(graphics, x, y, imageWidth, panelHeight);
        if (output != null)
            graphics.fill(x + OUTPUT_X, y + PANEL_HEIGHT + 2, x + imageWidth - 8, y + PANEL_HEIGHT + 18, FIELD);
        // address box field
        graphics.fill(x + 8, y + 20, x + 156, y + 36, FIELD);

        for (int i = 0; i < AddressFilter.MAX_ADDRESSES; i++) {
            int ex = x + ENTRY_X + (i % 2) * ENTRY_GAP_X;
            int ey = y + ENTRY_Y + (i / 2) * ENTRY_GAP_Y;
            boolean used = i < addresses.size();
            boolean hovered = used && hoveredEntry(mouseX, mouseY, false) == i;
            graphics.fill(ex, ey, ex + ENTRY_W, ey + ENTRY_H, used ? (hovered ? FIELD_HOVER : FIELD) : 0xFF6B6B6B);
        }

        // ghost filter slot (the result slot, if any, is the last slot and drawn with the inventory's)
        slotFrame(graphics, x + LogisticsNodeMenu.FILTER_SLOT_X - 1, y + LogisticsNodeMenu.FILTER_SLOT_Y - 1);

        if (menu.initial.smart()) {
            graphics.fill(x + 120, y + 3, x + 186, y + 17, FIELD);
            slotFrame(graphics, x + LogisticsNodeMenu.CONTENTS_SLOT_X - 1, y + LogisticsNodeMenu.FILTER_SLOT_Y - 1);
        }

        // player inventory
        int invX = x + LogisticsNodeMenu.INVENTORY_X;
        int invY = y + menu.inventoryY();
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
        if (menu.machine == null)
            graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        else {
            // Between the route arrows: which route this is.
            int left = 26, width = imageWidth - 50 - left;
            Component name = menu.machine.name();
            int textWidth = Math.min(font.width(name), width);
            graphics.drawString(font, font.substrByWidth(name, width).getString(), left + (width - textWidth) / 2, 8,
                0xFFFFFF, false);
            if (output != null)
                graphics.drawString(font, Component.translatable("gui.createevenmorerecipes.routed.output"), 8,
                    PANEL_HEIGHT + 6, 0xFFFFFF, false);
        }
        graphics.drawString(font, playerInventoryTitle, LogisticsNodeMenu.INVENTORY_X + 8,
            menu.inventoryY() + 6, 0x404040, false);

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

        if (menu.resultSlot >= 0) {
            Component makes = Component.translatable("gui.createevenmorerecipes.routed.result");
            graphics.drawString(font, makes, LogisticsNodeMenu.RESULT_SLOT_X - 4 - font.width(makes), labelY + 4, 0xFFFFFF, false);
        }
    }

    private boolean overResultSlot(int mouseX, int mouseY) {
        int sx = leftPos + LogisticsNodeMenu.RESULT_SLOT_X, sy = topPos + LogisticsNodeMenu.FILTER_SLOT_Y;
        return menu.resultSlot >= 0 && menu.getResult().isEmpty() && mouseX >= sx && mouseX < sx + 16 && mouseY >= sy
            && mouseY < sy + 16;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (hoveredEntry(mouseX, mouseY, true) >= 0)
            graphics.renderTooltip(font, Component.translatable("gui.createevenmorerecipes.logistics_node.remove"), mouseX, mouseY);
        else if (hoveredEntry(mouseX, mouseY, false) >= 0)
            graphics.renderTooltip(font, Component.translatable("gui.createevenmorerecipes.logistics_node.edit"), mouseX, mouseY);
        else if (output != null && mouseX >= leftPos + OUTPUT_X && mouseX < leftPos + imageWidth - 8
            && mouseY >= topPos + PANEL_HEIGHT + 2 && mouseY < topPos + PANEL_HEIGHT + 18 && !output.isFocused())
            graphics.renderComponentTooltip(font, List.of(
                Component.translatable("gui.createevenmorerecipes.routed.output.tooltip"),
                Component.translatable("gui.createevenmorerecipes.routed.output.blank").withStyle(ChatFormatting.GRAY)),
                mouseX, mouseY);
        else if (overResultSlot(mouseX, mouseY))
            graphics.renderComponentTooltip(font, List.of(
                Component.translatable("gui.createevenmorerecipes.routed.result.tooltip"),
                Component.translatable("gui.createevenmorerecipes.routed.result.blank").withStyle(ChatFormatting.GRAY)),
                mouseX, mouseY);
        else
            renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void removed() {
        send();
        super.removed();
    }

    private void send() {
        if (sent)
            return;
        sent = true;
        // An address typed but never added still counts.
        if (!input.getValue().isBlank())
            addEntry();
        String filterAddress = menu.getFilter().isEmpty() ? "" : PackageItem.getAddress(menu.getFilter());
        AddressFilter result = AddressFilter.of(deny, addresses, filterAddress, menu.initial.smart(), menu.getContents(), cost,
            menu.initial.role(), invert);
        if (menu.machine != null)
            PacketDistributor.sendToServer(new RoutePackets.Configure(menu.machine.pos(), menu.machine.index(),
                LaneRoute.of(result, output == null ? "" : output.getValue(),
                    menu.resultSlot >= 0 ? menu.getResult().getItem() : Items.AIR)));
        else
            PacketDistributor.sendToServer(menu.isHeldFilter()
                ? LogisticsNodePackets.Configure.forHeld(result)
                : LogisticsNodePackets.Configure.forLink(menu.lift, menu.connection, result));
    }
}
