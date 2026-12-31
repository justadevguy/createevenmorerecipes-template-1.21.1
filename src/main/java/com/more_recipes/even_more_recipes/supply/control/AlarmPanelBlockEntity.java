package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.List;

/** Rows are min (first) and max (second, 0 = none); a row outside them alarms: redstone on, comparator = rows alarming. */
public class AlarmPanelBlockEntity extends RulesBlockEntity {

    public static final int OK = 0;
    public static final int LOW = 1;
    public static final int HIGH = 2;

    private int[] states = new int[0];
    private int[] stock = new int[0];
    private int timer;

    public AlarmPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int alarms() {
        return (int) Arrays.stream(states).filter(state -> state != OK).count();
    }

    public int stateOf(int row) {
        return row < states.length ? states[row] : OK;
    }

    public int stockOf(int row) {
        return row < stock.length ? stock[row] : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer % 20 != 0)
            return;
        check();
    }

    private void check() {
        int before = alarms();
        int[] nextStates = new int[rows.size()];
        int[] nextStock = new int[rows.size()];
        InventorySummary summary = rows.isEmpty() ? null : LogisticsManager.getSummaryOfNetwork(network, false);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int have = summary.getCountOf(row.stack);
            nextStock[i] = have;
            nextStates[i] = have < row.first ? LOW : row.second > 0 && have > row.second ? HIGH : OK;
        }
        if (Arrays.equals(states, nextStates) && Arrays.equals(stock, nextStock))
            return;
        states = nextStates;
        stock = nextStock;
        if (alarms() != before) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        sendData();
    }

    @Override
    protected void changed() {
        check();
        super.changed();
    }

    @Override
    public void screenData(CompoundTag data) {
        check();
        super.screenData(data);
        data.putIntArray("Stock", stock);
        data.putIntArray("States", states);
    }

    public Component line(int index) {
        Row row = rows.get(index);
        String key = switch (stateOf(index)) {
            case LOW -> "low";
            case HIGH -> "high";
            default -> "ok";
        };
        return Component.translatable("createevenmorerecipes.stock_alarm." + key, name(row.stack),
            amount(row.stack, stockOf(index)));
    }

    @Override
    protected Row newRow(net.minecraft.world.item.ItemStack stack) {
        return new Row(stack, FluidStock.is(stack) ? 1000 : 16, 0);
    }

    @Override
    protected void goggleLines(List<Component> lines) {
        for (int i = 0; i < rows.size(); i++)
            lines.add(line(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putIntArray("States", states);
        tag.putIntArray("Stock", stock);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        states = tag.getIntArray("States");
        stock = tag.getIntArray("Stock");
    }
}
