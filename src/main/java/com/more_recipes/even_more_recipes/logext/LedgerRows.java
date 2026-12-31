package com.more_recipes.even_more_recipes.logext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * The count per item kind kept by the ledger extensions (Link Ledger, Gauge Ledger): at most {@code kinds} rows (the smallest
 * row makes room for a new kind) and a running total. Saved as {@code Total} plus a {@code Rows} list of {@code Item} / {@code N}.
 */
public final class LedgerRows {

    /** One row: the item (count 1) and how many were counted. */
    public record Row(ItemStack stack, long count) {}

    /** A block entity that shows ledger rows (read by {@link LedgerDisplaySource}). */
    public interface Holder {
        List<Row> topRows();
    }

    private final int kinds;
    private final List<Row> rows = new ArrayList<>();
    private long total;

    public LedgerRows(int kinds) {
        this.kinds = kinds;
    }

    public long total() {
        return total;
    }

    public boolean isEmpty() {
        return total == 0 && rows.isEmpty();
    }

    public void add(ItemStack stack, long count) {
        total += count;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (ItemStack.isSameItemSameComponents(row.stack(), stack)) {
                rows.set(i, new Row(row.stack(), row.count() + count));
                return;
            }
        }
        if (rows.size() >= kinds)
            rows.remove(rows.stream().min(Comparator.comparingLong(Row::count)).orElseThrow());
        rows.add(new Row(stack.copyWithCount(1), count));
    }

    public void clear() {
        rows.clear();
        total = 0;
    }

    /** The {@code n} biggest rows, biggest first. */
    public List<Row> top(int n) {
        List<Row> sorted = new ArrayList<>(rows);
        sorted.sort(Comparator.comparingLong(Row::count).reversed());
        return sorted.size() > n ? sorted.subList(0, n) : sorted;
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("Total", total);
        ListTag list = new ListTag();
        for (Row row : rows) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", row.stack().save(registries));
            entry.putLong("N", row.count());
            list.add(entry);
        }
        tag.put("Rows", list);
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        total = tag.getLong("Total");
        rows.clear();
        ListTag list = tag.getList("Rows", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack.parse(registries, entry.getCompound("Item")).ifPresent(stack -> rows.add(new Row(stack, entry.getLong("N"))));
        }
    }
}
