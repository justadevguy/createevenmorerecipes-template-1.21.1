package com.more_recipes.even_more_recipes.logext.link;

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
 * Link Ledger: meters what the Stock Link sends. It keeps a count per item kind (the {@value #KINDS} biggest are kept, the
 * top {@value #ROWS} shown by a Display Link and the goggles), the total, and a comparator signal of 15 for 2 seconds after
 * every send. A redstone signal turning on clears the ledger. The counts are what the link promised to a request.
 */
public class LinkLedgerBlockEntity extends LinkExtBlockEntity implements LedgerRows.Holder {

    public static final int KINDS = 32;
    public static final int ROWS = 8;
    public static final int ACTIVE_TICKS = 40;
    public static final int SYNC_TICKS = 20;

    private final LedgerRows rows = new LedgerRows(KINDS);
    private int active;
    private boolean dirty;
    private int syncIn;

    public LinkLedgerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public List<LedgerRows.Row> topRows() {
        return rows.top(ROWS);
    }

    public long total() {
        return rows.total();
    }

    @Override
    public int comparatorSignal() {
        return active > 0 ? 15 : 0;
    }

    @Override
    public void sent(ItemStack stack, int count) {
        rows.add(stack, count);
        if (active == 0)
            notifyComparator();
        active = ACTIVE_TICKS;
        dirty = true;
        setChanged();
    }

    private void notifyComparator() {
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public void onStateChanged() {
        if (LogExtLockBlock.isPowered(getBlockState()) && !rows.isEmpty()) {
            rows.clear();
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
            notifyComparator();
        if (dirty && --syncIn <= 0) {
            syncIn = SYNC_TICKS;
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        rows.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rows.read(tag, registries);
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "linkledger.total", total()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "linkledger.total", total()), ChatFormatting.GREEN));
        List<LedgerRows.Row> top = topRows();
        if (top.isEmpty()) {
            tooltip.add(line(Component.translatable(KEY + "linkledger.empty"), ChatFormatting.DARK_GRAY));
            return;
        }
        for (LedgerRows.Row row : top)
            tooltip.add(line(Component.literal(row.count() + " x ").append(row.stack().getHoverName()), ChatFormatting.GRAY));
    }
}
