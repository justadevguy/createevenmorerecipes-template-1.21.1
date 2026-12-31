package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.FluidStock;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Network Monitor and Network Remote: the network's stock (left), reserve, order and watch the chosen stack (right) and,
 * on a monitor, half an hour of items arriving (green), leaving (red) and the watched stack's level (white).
 */
public class StockScreen extends Screen {

    private static final int WIDTH = 320;
    private static final int HEIGHT = 222;
    private static final int LIST = 150;
    private static final int ROWS = 9;
    private static final int ROW = 18;

    private record Entry(ItemStack stack, int count, int reserved) {}

    private CompoundTag data;
    private final List<Entry> shown = new ArrayList<>();
    private ItemStack selected = ItemStack.EMPTY;
    private int scroll;
    private int amount = 1;
    private int age;
    private EditBox search;
    private EditBox address;

    private StockScreen(CompoundTag data) {
        super(Component.translatable(data.getBoolean("Remote") ? "item.createevenmorerecipes.network_remote"
            : "block.createevenmorerecipes.network_monitor"));
        this.data = data;
    }

    public static void open(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof StockScreen screen) {
            screen.data = data;
            screen.filter();
        } else {
            mc.setScreen(new StockScreen(data));
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private void press(int action, int value, String text) {
        PacketDistributor.sendToServer(new ControlPackets.Press(BlockPos.of(data.getLong("Pos")),
            data.getBoolean("Remote"), action, value, selected, text));
    }

    private int step() {
        int step = hasShiftDown() ? 64 : hasControlDown() ? 10 : 1;
        return FluidStock.is(selected) ? step * 1000 : step;
    }

    private void change(int direction) {
        amount = (int) Math.max(0, Math.min(RulesBlockEntity.MAX_ITEMS * 10L, amount + (long) direction * step()));
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        search = new EditBox(font, x + 8, y + 18, LIST - 4, 14, Component.empty());
        search.setHint(Component.translatable("createevenmorerecipes.control.search"));
        search.setResponder(value -> {
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);
        int rx = x + LIST + 12;
        addRenderableWidget(Button.builder(Component.literal("-"), b -> change(-1)).bounds(rx, y + 44, 20, 16).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(1)).bounds(rx + 132, y + 44, 20, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.reserve"),
            b -> press(ControlPackets.RESERVE, amount, "")).bounds(rx, y + 64, 75, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.release"),
            b -> press(ControlPackets.RESERVE, 0, "")).bounds(rx + 77, y + 64, 75, 16).build());
        String typed = address == null ? "" : address.getValue();
        address = new EditBox(font, rx, y + 86, 100, 14, Component.empty());
        address.setMaxLength(64);
        address.setValue(typed);
        address.setHint(Component.translatable("createevenmorerecipes.control.address"));
        addRenderableWidget(address);
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.order"),
            b -> press(ControlPackets.ORDER, amount, address.getValue())).bounds(rx + 102, y + 85, 50, 16).build());
        if (!data.getBoolean("Remote"))
            addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.watch"),
                b -> press(ControlPackets.WATCH, 0, "")).bounds(rx, y + 104, 75, 16).build());
        filter();
    }

    private void filter() {
        shown.clear();
        String wanted = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT);
        ListTag list = data.getList("Stock", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag row = list.getCompound(i);
            ItemStack stack = StackRows.stack(row, minecraft.level.registryAccess());
            if (!stack.isEmpty() && RulesBlockEntity.name(stack).getString().toLowerCase(Locale.ROOT).contains(wanted))
                shown.add(new Entry(stack, row.getInt("Count"), row.getInt("Reserved")));
        }
        scroll = Math.max(0, Math.min(scroll, shown.size() - ROWS));
    }

    @Override
    public void tick() {
        // A fresh snapshot every two seconds.
        if (++age % 40 == 0)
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
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.drawString(font, title, x + 8, y + 6, 0xFFFFFF);
        if (shown.isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.control.no_stock"), x + 8, y + 40,
                0x90A0AA);
        Entry chosen = null;
        for (Entry entry : shown)
            if (ItemStack.isSameItemSameComponents(entry.stack, selected))
                chosen = entry;
        for (int i = 0; i < Math.min(ROWS, shown.size() - scroll); i++) {
            Entry entry = shown.get(scroll + i);
            int rowY = y + 36 + i * ROW;
            if (entry == chosen)
                graphics.fill(x + 6, rowY - 1, x + LIST + 4, rowY + ROW - 1, 0xFF34506A);
            graphics.renderItem(entry.stack, x + 8, rowY);
            graphics.drawString(font, font.plainSubstrByWidth(RulesBlockEntity.name(entry.stack).getString(), LIST - 26),
                x + 28, rowY, 0xFFFFFF);
            graphics.drawString(font, RulesBlockEntity.amount(entry.stack, entry.count)
                + (entry.reserved > 0 ? "  [" + RulesBlockEntity.amount(entry.stack, entry.reserved) + "]" : ""),
                x + 28, rowY + 9, entry.reserved > 0 ? 0xE0D060 : 0x90A0AA);
        }
        int rx = x + LIST + 12;
        graphics.drawString(font, selected.isEmpty() ? Component.translatable("createevenmorerecipes.control.pick")
            : RulesBlockEntity.name(selected), rx, y + 30, 0x78C8E0);
        graphics.drawCenteredString(font, RulesBlockEntity.amount(selected, amount), rx + 76, y + 48, 0xFFFFFF);
        if (!data.getBoolean("Remote"))
            graph(graphics, rx, y + 126, 152, 84);
    }

    private void graph(GuiGraphics graphics, int x, int y, int wide, int high) {
        graphics.fill(x, y, x + wide, y + high, 0xFF101820);
        int[] in = data.getIntArray("In");
        int[] out = data.getIntArray("Out");
        int[] level = data.getIntArray("Level");
        int peak = 1;
        for (int value : in)
            peak = Math.max(peak, value);
        for (int value : out)
            peak = Math.max(peak, value);
        int half = high / 2 - 1;
        int mid = y + high / 2;
        int columns = Math.min(wide, in.length);
        for (int i = 0; i < columns; i++) {
            int index = in.length - columns + i;
            int column = x + wide - columns + i;
            graphics.fill(column, mid - (int) Math.ceil(in[index] * (double) half / peak), column + 1, mid, 0xFF60D060);
            graphics.fill(column, mid, column + 1, mid + (int) Math.ceil(out[index] * (double) half / peak), 0xFFE06050);
        }
        int top = 1;
        for (int value : level)
            top = Math.max(top, value);
        for (int i = 0; i < Math.min(wide, level.length); i++) {
            int index = level.length - Math.min(wide, level.length) + i;
            int column = x + wide - Math.min(wide, level.length) + i;
            int row = y + high - 2 - (int) (level[index] * (double) (high - 4) / top);
            graphics.fill(column, row, column + 1, row + 1, 0xFFFFFFFF);
        }
        graphics.drawString(font, Component.translatable("createevenmorerecipes.control.peak", peak), x + 2, y + 2, 0x90A0AA);
        if (data.contains("Watched")) {
            ItemStack watched = ItemStack.parseOptional(minecraft.level.registryAccess(), data.getCompound("Watched"));
            graphics.renderItem(watched, x + wide - 18, y + 2);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = (int) Math.floor((mouseY - top() - 35) / ROW);
        if (mouseX >= left() + 6 && mouseX < left() + LIST + 4 && row >= 0 && row < ROWS && scroll + row < shown.size()) {
            Entry entry = shown.get(scroll + row);
            selected = entry.stack;
            amount = entry.reserved > 0 ? entry.reserved : FluidStock.is(selected) ? 1000 : 1;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= left() + LIST + 8)
            change(scrollY > 0 ? 1 : -1);
        else
            scroll = Math.max(0, Math.min(scroll + (scrollY > 0 ? -1 : 1), shown.size() - ROWS));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
