package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.tracking.PackageLedger;
import com.more_recipes.even_more_recipes.supply.tracking.TrackingPackets;
import com.more_recipes.even_more_recipes.trolley.PriorityTagItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** The Tracking Tablet: the shipments (left), the chosen one's history (right) and the priority rules (below). */
public class TrackingScreen extends Screen {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 222;
    private static final int LIST = 134;
    private static final int ROWS = 11;
    private static final int ROW = 11;
    private static final int RULES_SHOWN = 3;

    private CompoundTag data;
    private int selected;
    private int scroll;
    private int ruleScroll;
    private int newLevel = 1;
    private String typed = "";
    private EditBox pattern;

    private TrackingScreen(CompoundTag data) {
        super(Component.translatable("item.createevenmorerecipes.tracking_tablet"));
        this.data = data;
        this.selected = data.getInt("Selected");
    }

    public static void open(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TrackingScreen screen) {
            screen.data = data;
            screen.rebuildWidgets();
        } else {
            mc.setScreen(new TrackingScreen(data));
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private ListTag shipments() {
        return data.getList("Shipments", Tag.TAG_COMPOUND);
    }

    private ListTag rules() {
        return data.getList("Rules", Tag.TAG_COMPOUND);
    }

    @Override
    protected void init() {
        int x = left();
        int y = top() + 156;
        pattern = new EditBox(font, x + 8, y, 140, 16, Component.translatable("createevenmorerecipes.tracking.pattern"));
        pattern.setMaxLength(64);
        pattern.setValue(typed);
        pattern.setResponder(value -> typed = value);
        pattern.setHint(Component.translatable("createevenmorerecipes.tracking.pattern"));
        addRenderableWidget(pattern);
        addRenderableWidget(Button.builder(PriorityTagItem.describe(newLevel), button -> {
            newLevel = newLevel % PriorityTagItem.MAX + 1;
            button.setMessage(PriorityTagItem.describe(newLevel));
        }).bounds(x + 152, y, 90, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.tracking.add"), button -> {
            if (!typed.isBlank()) {
                PacketDistributor.sendToServer(new TrackingPackets.SetRule(typed, newLevel));
                typed = "";
            }
        }).bounds(x + 246, y, 66, 16).build());
        ListTag rules = rules();
        ruleScroll = Math.max(0, Math.min(ruleScroll, rules.size() - RULES_SHOWN));
        for (int i = 0; i < Math.min(RULES_SHOWN, rules.size() - ruleScroll); i++) {
            String name = rules.getCompound(ruleScroll + i).getString("Pattern");
            addRenderableWidget(Button.builder(Component.literal("x"),
                    button -> PacketDistributor.sendToServer(new TrackingPackets.SetRule(name, 0)))
                .bounds(x + WIDTH - 24, y + 20 + i * 14, 16, 12).build());
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xF0202830);
        graphics.renderOutline(x, y, WIDTH, HEIGHT, 0xFF78C8E0);
        graphics.fill(x + LIST + 6, y + 18, x + LIST + 7, y + 150, 0xFF486070);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.drawString(font, title, x + 8, y + 6, 0xFFFFFF);
        ListTag shipments = shipments();
        long now = data.getLong("Now");
        if (shipments.isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.tracking.none"), x + 8, y + 22, 0x90A0AA);
        CompoundTag chosen = null;
        for (int i = 0; i < shipments.size(); i++)
            if (shipments.getCompound(i).getInt("N") == selected)
                chosen = shipments.getCompound(i);
        for (int i = 0; i < Math.min(ROWS, shipments.size() - scroll); i++) {
            CompoundTag row = shipments.getCompound(scroll + i);
            int rowY = y + 20 + i * ROW;
            if (row.getInt("N") == selected)
                graphics.fill(x + 6, rowY - 1, x + LIST + 2, rowY + ROW - 1, 0xFF34506A);
            String text = "#" + row.getInt("N") + " " + (row.getString("Address").isBlank() ? "-" : row.getString("Address"));
            graphics.drawString(font, font.plainSubstrByWidth(text, LIST - 6), x + 8, rowY, colour(row, now));
        }
        if (chosen != null)
            details(graphics, chosen, x + LIST + 12, y + 20, WIDTH - LIST - 18, now);
        ListTag rules = rules();
        graphics.drawString(font, Component.translatable("createevenmorerecipes.tracking.rules"), x + 8, y + 146, 0x78C8E0);
        for (int i = 0; i < Math.min(RULES_SHOWN, rules.size() - ruleScroll); i++) {
            CompoundTag rule = rules.getCompound(ruleScroll + i);
            graphics.drawString(font, Component.literal(rule.getString("Pattern") + "  ")
                .append(PriorityTagItem.describe(rule.getInt("Level"))), x + 8, y + 178 + i * 14, 0xFFFFFF);
        }
    }

    private static int colour(CompoundTag row, long now) {
        return switch (PackageLedger.Status.values()[row.getInt("Status")]) {
            case DELIVERED -> 0x80E080;
            case RECOVERED -> 0xE0D060;
            case RELEASED -> 0x90A0AA;
            case IN_TRANSIT -> overdue(row, now) ? 0xFF7060 : 0xFFFFFF;
        };
    }

    private static boolean overdue(CompoundTag row, long now) {
        ListTag events = row.getList("Events", Tag.TAG_COMPOUND);
        return !events.isEmpty()
            && now - events.getCompound(events.size() - 1).getLong("Time") >= PackageLedger.OVERDUE;
    }

    private void details(GuiGraphics graphics, CompoundTag row, int x, int y, int wide, long now) {
        PackageLedger.Status status = PackageLedger.Status.values()[row.getInt("Status")];
        String key = status == PackageLedger.Status.IN_TRANSIT && overdue(row, now) ? "overdue"
            : status.name().toLowerCase(java.util.Locale.ROOT);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal("#" + row.getInt("N") + " ").append(
            Component.translatable("createevenmorerecipes.tracking.status." + key)));
        if (row.getInt("Priority") > 0)
            lines.add(PriorityTagItem.describe(row.getInt("Priority")));
        ListTag items = row.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            lines.add(Component.literal(item.getInt("Count") + "x ").append(BuiltInRegistries.ITEM
                .get(ResourceLocation.parse(item.getString("Item"))).getDescription()));
        }
        ListTag events = row.getList("Events", Tag.TAG_COMPOUND);
        for (int i = events.size() - 1; i >= 0; i--) {
            CompoundTag event = events.getCompound(i);
            long minutes = Math.max(0, now - event.getLong("Time")) / 1200;
            lines.add(Component.translatable("createevenmorerecipes.tracking.event." + event.getString("Key"), minutes));
            lines.add(Component.literal("  " + event.getString("Place")));
        }
        int line = 0;
        for (Component text : lines) {
            if (line >= 12)
                break;
            graphics.drawString(font, font.plainSubstrByWidth(text.getString(), wide), x, y + line * 10, 0xE0E8F0);
            line++;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = (int) ((mouseY - top() - 19) / ROW);
        ListTag shipments = shipments();
        if (mouseX >= left() + 6 && mouseX < left() + LIST + 2 && mouseY >= top() + 19 && row < ROWS
            && scroll + row < shipments.size()) {
            selected = shipments.getCompound(scroll + row).getInt("N");
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step = scrollY > 0 ? -1 : 1;
        if (mouseY >= top() + 170) {
            ruleScroll = Math.max(0, Math.min(ruleScroll + step, rules().size() - RULES_SHOWN));
            rebuildWidgets();
        } else {
            scroll = Math.max(0, Math.min(scroll + step, shipments().size() - ROWS));
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
