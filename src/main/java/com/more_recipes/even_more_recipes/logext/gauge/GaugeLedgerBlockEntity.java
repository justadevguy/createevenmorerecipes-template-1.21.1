package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.LedgerRows;
import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Ledger: keeps score of the gauge's requests. It counts every request (and restock order) the gauge's panels send and
 * the items each one promised, per item kind ({@value #KINDS} kept, the top {@value #ROWS} shown by a Display Link and the goggles).
 * Comparator: 15 for 2 seconds after a request. A redstone signal turning on clears it. Counted when the request goes out,
 * like the gauge's own promise.
 */
public class GaugeLedgerBlockEntity extends GaugeExtBlockEntity implements LedgerRows.Holder {

    public static final int KINDS = 16;
    public static final int ROWS = 8;
    public static final int ACTIVE_TICKS = 40;
    public static final int SYNC_TICKS = 20;

    private final LedgerRows rows = new LedgerRows(KINDS);
    private long requests;
    private int active;
    private boolean dirty;
    private int syncIn;

    public GaugeLedgerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public List<LedgerRows.Row> topRows() {
        return rows.top(ROWS);
    }

    public long requests() {
        return requests;
    }

    public long promisedTotal() {
        return rows.total();
    }

    @Override
    public int comparatorSignal() {
        return active > 0 ? 15 : 0;
    }

    @Override
    public void promised(ItemStack stack, int count) {
        requests++;
        rows.add(stack, count);
        if (active == 0 && level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        active = ACTIVE_TICKS;
        dirty = true;
        setChanged();
    }

    @Override
    public void onStateChanged() {
        if (LogExtLockBlock.isPowered(getBlockState()) && (requests > 0 || !rows.isEmpty())) {
            rows.clear();
            requests = 0;
            dirty = true;
            setChanged();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (active > 0 && --active == 0)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (dirty && --syncIn <= 0) {
            syncIn = SYNC_TICKS;
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Requests", requests);
        rows.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        requests = tag.getLong("Requests");
        rows.read(tag, registries);
    }

    private MutableComponent summary() {
        return Component.translatable(KEY + "gaugeledger.total", requests, rows.total());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(summary());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(summary(), ChatFormatting.GREEN));
        List<LedgerRows.Row> top = topRows();
        if (top.isEmpty()) {
            tooltip.add(line(Component.translatable(KEY + "gaugeledger.empty"), ChatFormatting.DARK_GRAY));
            return;
        }
        for (LedgerRows.Row row : top)
            tooltip.add(line(Component.literal(row.count() + " x ").append(row.stack().getHoverName()), ChatFormatting.GRAY));
    }
}
