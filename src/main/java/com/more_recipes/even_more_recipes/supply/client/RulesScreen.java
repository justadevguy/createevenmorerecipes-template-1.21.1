package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.more_recipes.even_more_recipes.supply.control.AlarmPanelBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.ControlPackets;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.StackRows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Stock Alarm Panel (min and max per row) and Order Scheduler (count per row, address, interval). Scroll over a number
 * to change it (Ctrl 10, Shift 64; buckets for a fluid); click the x to drop a row.
 */
public class RulesScreen extends Screen {

    private static final int WIDTH = 250;
    private static final int HEIGHT = 190;
    private static final int ROW = 20;

    private CompoundTag data;
    private int age;

    private RulesScreen(CompoundTag data) {
        super(Component.translatable(data.getBoolean("Scheduler") ? "block.createevenmorerecipes.order_scheduler"
            : "block.createevenmorerecipes.stock_alarm_panel"));
        this.data = data;
    }

    public static void open(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof RulesScreen screen) {
            screen.data = data;
        } else {
            mc.setScreen(new RulesScreen(data));
        }
    }

    private boolean scheduler() {
        return data.getBoolean("Scheduler");
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private void press(int action, int value, String text) {
        PacketDistributor.sendToServer(new ControlPackets.Press(BlockPos.of(data.getLong("Pos")), false, action, value,
            ItemStack.EMPTY, text));
    }

    private Component intervalName() {
        return Component.translatable("createevenmorerecipes.order_scheduler.interval." + data.getInt("Interval"));
    }

    @Override
    protected void init() {
        if (!scheduler())
            return;
        int x = left();
        int y = top() + HEIGHT - 44;
        EditBox address = new EditBox(font, x + 8, y, 160, 16, Component.empty());
        address.setMaxLength(64);
        address.setValue(data.getString("Address"));
        address.setHint(Component.translatable("createevenmorerecipes.control.address"));
        address.setResponder(value -> press(ControlPackets.ADDRESS, 0, value));
        addRenderableWidget(address);
        addRenderableWidget(Button.builder(intervalName(), button -> press(ControlPackets.INTERVAL,
            data.getInt("Interval") + 1, "")).bounds(x + 172, y, 70, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.send_now"),
            button -> press(ControlPackets.SEND, 0, "")).bounds(x + 172, y + 20, 70, 16).build());
    }

    @Override
    public void tick() {
        if (++age % 20 == 0)
            press(ControlPackets.REFRESH, 0, "");
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left(), top(), left() + WIDTH, top() + HEIGHT, 0xF0202830);
        graphics.renderOutline(left(), top(), WIDTH, HEIGHT, 0xFF78C8E0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // The interval button follows the server.
        children().stream().filter(child -> child instanceof Button).findFirst()
            .ifPresent(child -> ((Button) child).setMessage(intervalName()));
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.drawString(font, title, x + 8, y + 6, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(scheduler() ? "createevenmorerecipes.control.count"
            : "createevenmorerecipes.control.min"), x + 150, y + 6, 0x78C8E0);
        if (!scheduler())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.control.max"), x + 192, y + 6, 0x78C8E0);
        ListTag rows = data.getList("Rows", Tag.TAG_COMPOUND);
        if (rows.isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.control.add_hint"), x + 8, y + 24,
                0x90A0AA);
        int[] stock = data.getIntArray("Stock");
        int[] states = data.getIntArray("States");
        for (int i = 0; i < rows.size(); i++) {
            CompoundTag row = rows.getCompound(i);
            ItemStack stack = StackRows.stack(row, minecraft.level.registryAccess());
            int rowY = y + 18 + i * ROW;
            graphics.renderItem(stack, x + 8, rowY);
            String name = RulesBlockEntity.name(stack).getString();
            graphics.drawString(font, font.plainSubstrByWidth(name, 118), x + 28, rowY, 0xFFFFFF);
            if (!scheduler() && i < stock.length) {
                int state = i < states.length ? states[i] : AlarmPanelBlockEntity.OK;
                graphics.drawString(font, RulesBlockEntity.amount(stack, stock[i]), x + 28, rowY + 9,
                    state == AlarmPanelBlockEntity.OK ? 0x80E080 : 0xFF7060);
            }
            graphics.drawString(font, RulesBlockEntity.amount(stack, row.getInt("Count")), x + 150, rowY + 4, 0xFFFFFF);
            if (!scheduler())
                graphics.drawString(font, row.getInt("Second") == 0 ? "-"
                    : RulesBlockEntity.amount(stack, row.getInt("Second")), x + 192, rowY + 4, 0xFFFFFF);
            graphics.drawString(font, "x", x + WIDTH - 14, rowY + 4, 0xFF7060);
        }
        if (scheduler()) {
            int last = data.getInt("Last");
            Component status = Component.translatable("createevenmorerecipes.order_scheduler.status."
                + (last < 0 ? "never" : com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips.Result.values()[last].name()
                    .toLowerCase(java.util.Locale.ROOT)));
            int seconds = data.getInt("Left");
            graphics.drawString(font, status.getString() + (seconds < 0 ? "" : "  (" + seconds + "s)"), x + 8,
                y + HEIGHT - 20, 0x90A0AA);
        }
    }

    private int rowAt(double mouseY) {
        int row = (int) Math.floor((mouseY - top() - 17) / ROW);
        return row >= 0 && row < data.getList("Rows", Tag.TAG_COMPOUND).size() ? row : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = rowAt(mouseY);
        if (row >= 0 && mouseX >= left() + WIDTH - 20 && mouseX < left() + WIDTH) {
            press(ControlPackets.REMOVE_ROW, row, "");
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseY);
        int column = mouseX >= left() + 188 ? 1 : mouseX >= left() + 146 ? 0 : -1;
        if (row < 0 || column < 0 || column == 1 && scheduler() || scrollY == 0)
            return false;
        ItemStack stack = StackRows.stack(data.getList("Rows", Tag.TAG_COMPOUND).getCompound(row),
            minecraft.level.registryAccess());
        int step = (hasShiftDown() ? 64 : hasControlDown() ? 10 : 1) * (FluidStock.is(stack) ? 1000 : 1);
        press(column == 0 ? ControlPackets.ADJUST_FIRST : ControlPackets.ADJUST_SECOND,
            (scrollY > 0 ? step : -step) << 8 | row, "");
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
