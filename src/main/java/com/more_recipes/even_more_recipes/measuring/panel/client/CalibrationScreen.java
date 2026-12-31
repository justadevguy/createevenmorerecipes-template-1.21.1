package com.more_recipes.even_more_recipes.measuring.panel.client;

import java.util.Locale;

import com.more_recipes.even_more_recipes.measuring.panel.Link;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlockEntity;
import com.more_recipes.even_more_recipes.measuring.panel.PanelPackets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Label, scale and unit of one panel slot (Calibration Key, sneak-click). Both ends blank keeps the source's scale. */
public class CalibrationScreen extends Screen {

    private static final String K = "createevenmorerecipes.panel.screen.";
    private static final int WIDTH = 180;
    private static final int ROW = 32;

    private final BlockPos pos;
    private final int slot;
    private final Link link;
    private EditBox label, min, max, unit;
    private boolean unlink;

    public static void open(BlockPos pos, int slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof PanelBlockEntity panel && panel.link(slot) != null)
            mc.setScreen(new CalibrationScreen(pos, slot, panel.link(slot)));
    }

    private CalibrationScreen(BlockPos pos, int slot, Link link) {
        super(Component.translatable(K + "title", slot + 1));
        this.pos = pos;
        this.slot = slot;
        this.link = link;
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = height / 2 - 90;
        label = box(left, top + 24, WIDTH, link.label(), Link.MAX_TEXT);
        min = box(left, top + 24 + ROW, WIDTH / 2 - 4, link.scaled() ? number(link.min()) : "", 10);
        max = box(left + WIDTH / 2 + 4, top + 24 + ROW, WIDTH / 2 - 4, link.scaled() ? number(link.max()) : "", 10);
        min.setFilter(s -> s.matches("-?\\d*\\.?\\d*"));
        max.setFilter(s -> s.matches("-?\\d*\\.?\\d*"));
        unit = box(left, top + 24 + 2 * ROW, WIDTH, link.unit(), 8);
        addRenderableWidget(Button.builder(Component.translatable(K + "done"), b -> onClose())
            .bounds(left, top + 24 + 3 * ROW - 6, WIDTH / 2 - 4, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(K + "unlink"), b -> {
            unlink = true;
            onClose();
        }).bounds(left + WIDTH / 2 + 4, top + 24 + 3 * ROW - 6, WIDTH / 2 - 4, 20).build());
    }

    private EditBox box(int x, int y, int boxWidth, String value, int maxLength) {
        EditBox box = new EditBox(font, x, y, boxWidth, 16, Component.empty());
        box.setMaxLength(maxLength);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private static String number(float value) {
        return value == Math.rint(value) ? String.format(Locale.ROOT, "%.0f", value) : String.valueOf(value);
    }

    private static float parse(EditBox box, float fallback) {
        try {
            return Float.parseFloat(box.getValue().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = height / 2 - 90;
        graphics.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(K + "label"), left, label.getY() - 10, 0xA0A0A0);
        graphics.drawString(font, Component.translatable(K + "range"), left, min.getY() - 10, 0xA0A0A0);
        graphics.drawString(font, Component.translatable(K + "unit"), left, unit.getY() - 10, 0xA0A0A0);
    }

    @Override
    public void removed() {
        super.removed();
        if (label == null)
            return;
        boolean scaled = !min.getValue().isBlank() || !max.getValue().isBlank();
        PacketDistributor.sendToServer(new PanelPackets.Calibrate(pos, slot, unlink, label.getValue().trim(), scaled,
            parse(min, 0), parse(max, 100), unit.getValue().trim()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
