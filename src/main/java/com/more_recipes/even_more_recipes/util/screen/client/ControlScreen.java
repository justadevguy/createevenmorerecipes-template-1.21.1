package com.more_recipes.even_more_recipes.util.screen.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.util.screen.ScreenPackets;
import net.minecraft.client.gui.GuiGraphics;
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
 * A panel with a title, a list of rows that scrolls and can be searched, editable columns and a footer for more widgets. The
 * rows are the compounds of the list "Rows" in the data. A subclass says how a row looks and which columns it has; scrolling over a
 * number column changes it (Ctrl 10, Shift 64), clicking a cycle column steps it, the x removes the row.
 */
public abstract class ControlScreen extends Screen {

    protected static final int ROW = 20;
    private static final int TOP = 34;
    private static final int NAME = 28;

    /** {@code action} is sent with the row index; a number column also carries the step: {@code delta << 8 | row}. */
    protected record Column(int x, int width, Component header, Function<CompoundTag, String> text, int action, boolean cycle) {}

    protected CompoundTag data;
    private final List<Integer> shown = new ArrayList<>();
    private EditBox search;
    private int scroll;
    private int age;

    protected ControlScreen(Component title, CompoundTag data) {
        super(title);
        this.data = data;
    }

    protected abstract int wide();

    /** Rows seen at once. */
    protected abstract int visible();

    protected abstract ItemStack icon(CompoundTag row);

    protected abstract Component rowName(CompoundTag row);

    protected abstract List<Column> columns();

    /** A second line under the name, or null. */
    protected Component note(int index) {
        return null;
    }

    protected int noteColour(int index) {
        return 0x90A0AA;
    }

    /** The action of the x, or -1 when rows cannot be removed. */
    protected int removeAction() {
        return -1;
    }

    protected int footer() {
        return 0;
    }

    protected void footerWidgets(int x, int y) {}

    protected void renderFooter(GuiGraphics graphics, int x, int y) {}

    /** Said when there are no rows at all. */
    protected Component emptyText() {
        return Component.empty();
    }

    /** New data arrived; widgets are kept, so refresh their labels here. */
    protected void onData() {}

    protected final int left() {
        return (width - wide()) / 2;
    }

    protected final int top() {
        return (height - tall()) / 2;
    }

    private int tall() {
        return TOP + visible() * ROW + footer() + 6;
    }

    private BlockPos pos() {
        return BlockPos.of(data.getLong("Pos"));
    }

    public final boolean shows(CompoundTag other) {
        return other.getLong("Pos") == data.getLong("Pos") && other.getString("Screen").equals(data.getString("Screen"));
    }

    public final void update(CompoundTag next) {
        data = next;
        filter();
        onData();
    }

    protected final void press(int action, int value, String text) {
        PacketDistributor.sendToServer(new ScreenPackets.Press(pos(), action, value, text));
    }

    protected final ListTag rows() {
        return data.getList("Rows", Tag.TAG_COMPOUND);
    }

    @Override
    protected void init() {
        String typed = search == null ? "" : search.getValue();
        search = new EditBox(font, left() + wide() - 98, top() + 4, 90, 12, Component.empty());
        search.setHint(Component.translatable("createevenmorerecipes.control.search"));
        search.setValue(typed);
        search.setResponder(value -> {
            scroll = 0;
            filter();
        });
        addRenderableWidget(search);
        footerWidgets(left(), top() + TOP + visible() * ROW);
        filter();
    }

    private void filter() {
        shown.clear();
        String wanted = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT);
        ListTag rows = rows();
        for (int i = 0; i < rows.size(); i++)
            if (rowName(rows.getCompound(i)).getString().toLowerCase(Locale.ROOT).contains(wanted))
                shown.add(i);
        scroll = Math.max(0, Math.min(scroll, shown.size() - visible()));
    }

    @Override
    public void tick() {
        if (++age % 20 == 0)
            press(ScreenPackets.REFRESH, 0, "");
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left(), top(), left() + wide(), top() + tall(), 0xF0202830);
        graphics.renderOutline(left(), top(), wide(), tall(), 0xFF78C8E0);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), wide() - 110), x + 8, y + 6, 0xFFFFFF);
        for (Column column : columns())
            graphics.drawString(font, column.header(), x + column.x(), y + 22, 0x78C8E0);
        if (rows().isEmpty())
            graphics.drawString(font, emptyText(), x + 8, y + TOP + 2, 0x90A0AA);
        for (int i = 0; i < Math.min(visible(), shown.size() - scroll); i++) {
            int index = shown.get(scroll + i);
            CompoundTag row = rows().getCompound(index);
            int rowY = y + TOP + i * ROW;
            Component note = note(index);
            graphics.renderItem(icon(row), x + 8, rowY);
            int room = columns().isEmpty() ? wide() - NAME - 16 : columns().get(0).x() - NAME - 4;
            graphics.drawString(font, font.plainSubstrByWidth(rowName(row).getString(), room), x + NAME,
                note == null ? rowY + 4 : rowY, 0xFFFFFF);
            if (note != null)
                graphics.drawString(font, note, x + NAME, rowY + 9, noteColour(index));
            for (Column column : columns())
                graphics.drawString(font, column.text().apply(row), x + column.x(), rowY + 4, 0xFFFFFF);
            if (removeAction() >= 0)
                graphics.drawString(font, "x", x + wide() - 14, rowY + 4, 0xFF7060);
        }
        renderFooter(graphics, x, y + TOP + visible() * ROW);
    }

    /** The row under the mouse as an index into "Rows", or -1. */
    private int rowAt(double mouseX, double mouseY) {
        if (mouseX < left() || mouseX >= left() + wide())
            return -1;
        int line = (int) Math.floor((mouseY - top() - TOP + 1) / ROW);
        return line >= 0 && line < visible() && scroll + line < shown.size() ? shown.get(scroll + line) : -1;
    }

    private Column columnAt(double mouseX) {
        for (Column column : columns())
            if (mouseX >= left() + column.x() - 3 && mouseX < left() + column.x() + column.width())
                return column;
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            if (removeAction() >= 0 && mouseX >= left() + wide() - 20) {
                press(removeAction(), row, "");
                return true;
            }
            Column column = columnAt(mouseX);
            if (column != null && column.cycle()) {
                press(column.action(), row, "");
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0)
            return false;
        int row = rowAt(mouseX, mouseY);
        Column column = columnAt(mouseX);
        if (row >= 0 && column != null && !column.cycle()) {
            int step = (hasShiftDown() ? 64 : hasControlDown() ? 10 : 1) * stepScale(rows().getCompound(row));
            press(column.action(), (scrollY > 0 ? step : -step) << 8 | row, "");
        } else {
            scroll = Math.max(0, Math.min(scroll + (scrollY > 0 ? -1 : 1), shown.size() - visible()));
        }
        return true;
    }

    /** Multiplies the scroll step of a number column (1000 for fluids). */
    protected int stepScale(CompoundTag row) {
        return 1;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
