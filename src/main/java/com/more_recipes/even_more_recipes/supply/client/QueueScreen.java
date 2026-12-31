package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.tracking.TrackingPackets;
import com.more_recipes.even_more_recipes.trolley.PriorityTagItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** A packager's exit queue: move a package up or down, raise its priority, or take it out. */
public class QueueScreen extends Screen {

    private static final int WIDTH = 260;
    private static final int ROWS = 8;
    private static final int ROW = 18;
    private static final int HEIGHT = 32 + ROWS * ROW;

    private CompoundTag data;
    private int scroll;

    private QueueScreen(CompoundTag data) {
        super(Component.translatable("createevenmorerecipes.tracking.queue"));
        this.data = data;
    }

    public static void open(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof QueueScreen screen) {
            screen.data = data;
            screen.rebuildWidgets();
        } else {
            mc.setScreen(new QueueScreen(data));
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private ListTag queue() {
        return data.getList("Queue", Tag.TAG_COMPOUND);
    }

    @Override
    protected void init() {
        ListTag queue = queue();
        scroll = Math.max(0, Math.min(scroll, queue.size() - ROWS));
        BlockPos pos = BlockPos.of(data.getLong("Pos"));
        for (int i = 0; i < Math.min(ROWS, queue.size() - scroll); i++) {
            CompoundTag row = queue.getCompound(scroll + i);
            int y = top() + 24 + i * ROW;
            button(left() + WIDTH - 92, y, "▲", pos, row, TrackingPackets.UP);
            button(left() + WIDTH - 72, y, "▼", pos, row, TrackingPackets.DOWN);
            button(left() + WIDTH - 52, y, "!", pos, row, TrackingPackets.PRIORITY);
            button(left() + WIDTH - 28, y, "x", pos, row, TrackingPackets.RELEASE);
        }
    }

    private void button(int x, int y, String label, BlockPos pos, CompoundTag row, int action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> PacketDistributor.sendToServer(
                new TrackingPackets.QueueAction(pos, row.getInt("Index"), row.getInt("Number"), action)))
            .bounds(x, y, 18, 16).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left(), top(), left() + WIDTH, top() + HEIGHT, 0xF0202830);
        graphics.renderOutline(left(), top(), WIDTH, HEIGHT, 0xFF78C8E0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, title, left() + 8, top() + 8, 0xFFFFFF);
        ListTag queue = queue();
        if (queue.isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.tracking.queue_empty"),
                left() + 8, top() + 28, 0x90A0AA);
        for (int i = 0; i < Math.min(ROWS, queue.size() - scroll); i++) {
            CompoundTag row = queue.getCompound(scroll + i);
            int y = top() + 28 + i * ROW;
            String address = row.getString("Address").isBlank() ? "-" : row.getString("Address");
            String text = (row.getInt("Number") > 0 ? "#" + row.getInt("Number") + " " : "") + address
                + (row.getInt("Count") > 1 ? " x" + row.getInt("Count") : "");
            int priority = row.getInt("Priority");
            graphics.drawString(font, font.plainSubstrByWidth(text, 108), left() + 8, y, 0xFFFFFF);
            if (priority > 0)
                graphics.drawString(font, PriorityTagItem.describe(priority), left() + 120, y, 0xFFC040);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(scroll + (scrollY > 0 ? -1 : 1), queue().size() - ROWS));
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
