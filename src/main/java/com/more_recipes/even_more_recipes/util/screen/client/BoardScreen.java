package com.more_recipes.even_more_recipes.util.screen.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.more_recipes.even_more_recipes.supply.control.AlarmPanelBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.StackRows;
import com.more_recipes.even_more_recipes.util.board.BoardPress;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The screen of an alarm or order board ({@code util/board}). */
public class BoardScreen extends ControlScreen {

    private Button interval;

    public BoardScreen(CompoundTag data) {
        super(Component.translatable(data.getString("Title")), data);
    }

    private boolean orders() {
        return data.getBoolean("Orders");
    }

    @Override
    protected int wide() {
        return data.getBoolean("Priorities") ? 290 : 260;
    }

    @Override
    protected int visible() {
        return Math.min(6, data.getInt("MaxRows"));
    }

    @Override
    protected int footer() {
        return orders() ? 46 : 0;
    }

    @Override
    protected ItemStack icon(CompoundTag row) {
        return StackRows.stack(row, minecraft.level.registryAccess());
    }

    @Override
    protected Component rowName(CompoundTag row) {
        return RulesBlockEntity.name(icon(row));
    }

    private Column count(int x, String header, String key, int action) {
        return new Column(x, 40, Component.translatable(header), row -> key.equals("Second") && row.getInt(key) == 0 ? "-"
            : RulesBlockEntity.amount(icon(row), row.getInt(key)), action, false);
    }

    @Override
    protected List<Column> columns() {
        if (orders())
            return List.of(count(180, "createevenmorerecipes.control.count", "Count", BoardPress.FIRST));
        List<Column> columns = new ArrayList<>(List.of(count(150, "createevenmorerecipes.control.min", "Count", BoardPress.FIRST),
            count(195, "createevenmorerecipes.control.max", "Second", BoardPress.SECOND)));
        if (data.getBoolean("Priorities"))
            columns.add(new Column(240, 30, Component.translatable("createevenmorerecipes.board.priority"),
                row -> "!".repeat(row.getInt("Level") + 1), BoardPress.LEVEL, true));
        return columns;
    }

    @Override
    protected Component note(int index) {
        int[] stock = data.getIntArray("Stock");
        return orders() || index >= stock.length ? null
            : Component.literal(RulesBlockEntity.amount(icon(rows().getCompound(index)), stock[index]));
    }

    @Override
    protected int noteColour(int index) {
        int[] states = data.getIntArray("States");
        return index < states.length && states[index] != AlarmPanelBlockEntity.OK ? 0xFF7060 : 0x80E080;
    }

    @Override
    protected int stepScale(CompoundTag row) {
        return FluidStock.is(icon(row)) ? 1000 : 1;
    }

    @Override
    protected int removeAction() {
        return BoardPress.REMOVE;
    }

    @Override
    protected Component emptyText() {
        return Component.translatable("createevenmorerecipes.control.add_hint");
    }

    private Component intervalName() {
        return Component.translatable("createevenmorerecipes.order_scheduler.interval." + data.getInt("Interval"));
    }

    @Override
    protected void footerWidgets(int x, int y) {
        if (!orders())
            return;
        EditBox address = new EditBox(font, x + 8, y + 4, 160, 16, Component.empty());
        address.setMaxLength(64);
        address.setValue(data.getString("Address"));
        address.setHint(Component.translatable("createevenmorerecipes.control.address"));
        address.setResponder(value -> press(BoardPress.ADDRESS, 0, value));
        addRenderableWidget(address);
        interval = addRenderableWidget(Button.builder(intervalName(), button -> press(BoardPress.INTERVAL,
            data.getInt("Interval") + 1, "")).bounds(x + wide() - 78, y + 4, 70, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.control.send_now"),
            button -> press(BoardPress.SEND, 0, "")).bounds(x + wide() - 78, y + 24, 70, 16).build());
    }

    @Override
    protected void onData() {
        if (interval != null)
            interval.setMessage(intervalName());
    }

    @Override
    protected void renderFooter(GuiGraphics graphics, int x, int y) {
        if (!orders())
            return;
        int last = data.getInt("Last");
        Component status = Component.translatable("createevenmorerecipes.order_scheduler.status."
            + (last < 0 ? "never" : OrderSlips.Result.values()[last].name().toLowerCase(Locale.ROOT)));
        int seconds = data.getInt("Left");
        graphics.drawString(font, status.getString() + (seconds < 0 ? "" : "  (" + seconds + "s)"), x + 8, y + 28, 0x90A0AA);
    }
}
