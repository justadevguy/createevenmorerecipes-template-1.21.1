package com.more_recipes.even_more_recipes.awayfactory;

import net.minecraft.world.level.material.Fluid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.TreeMap;
import org.jetbrains.annotations.Nullable;

/**
 * What a Ledger saw its factory do: items taken out of the input storages and put into the output storages over a few equal windows,
 * and the machines that stood there. Saved with the Ledger. The recipes are looked at again on every payout ({@link RecipeSolver}), so
 * a datapack reload never pays by old recipes.
 */
public class Measurement {

    /** Windows of one measurement; the slowest one sets the speed. */
    public static final int WINDOWS = 4;
    private static final String DOCK_POS = "DockPos";
    private static final String FLUID = "fluid:";

    public final Map<Object, Long> inputs = new HashMap<>();
    public final Map<BlockPos, Map<Object, Long>> outputs = new HashMap<>();
    /** Items put out per finished window. */
    public final List<Long> windows = new ArrayList<>();
    public Map<String, Integer> machines = new TreeMap<>();
    public long ticks;
    private long windowItems;

    public void took(Object item, long count) {
        inputs.merge(item, count, Long::sum);
    }

    public void made(BlockPos dock, Object item, long count) {
        outputs.computeIfAbsent(dock.immutable(), p -> new HashMap<>()).merge(item, count, Long::sum);
        windowItems += weight(item, count);
    }

    /** What Harvest Docks saw arrive: paid without inputs, under a fixed cap. */
    public final Map<BlockPos, Map<Object, Long>> harvest = new HashMap<>();

    public void harvested(BlockPos dock, Object item, long count) {
        harvest.computeIfAbsent(dock.immutable(), p -> new HashMap<>()).merge(item, count, Long::sum);
        windowItems += count;
    }

    /** A quarter bucket of a fluid counts like one item when windows are compared. */
    private static long weight(Object key, long count) {
        return key instanceof Fluid ? Math.max(1, count / 250) : count;
    }

    public void closeWindow(long length) {
        windows.add(windowItems);
        windowItems = 0;
        ticks += length;
    }

    /** Items made in total, over all output docks. */
    public Map<Object, Long> outputTotals() {
        Map<Object, Long> totals = new HashMap<>();
        for (Map<Object, Long> dock : outputs.values())
            dock.forEach((item, count) -> totals.merge(item, count, Long::sum));
        return totals;
    }

    /** The slowest window's speed as a part of the average one's: 1 for a steady factory, 0 for one that stood still. */
    public double steadiness() {
        long total = windows.stream().mapToLong(Long::longValue).sum();
        if (total == 0)
            return 0;
        long slowest = windows.stream().mapToLong(Long::longValue).min().orElse(0);
        return slowest * (double) windows.size() / total;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put("In", saveItems(inputs));
        tag.put("Out", saveDocks(outputs));
        tag.put("Harvest", saveDocks(harvest));
        tag.putLongArray("Windows", windows);
        CompoundTag seen = new CompoundTag();
        machines.forEach(seen::putInt);
        tag.put("Machines", seen);
        tag.putLong("Ticks", ticks);
        return tag;
    }

    public static Measurement load(CompoundTag tag) {
        Measurement m = new Measurement();
        loadItems(tag.getCompound("In"), m.inputs);
        loadDocks(tag.getList("Out", Tag.TAG_COMPOUND), m.outputs);
        loadDocks(tag.getList("Harvest", Tag.TAG_COMPOUND), m.harvest);
        for (long window : tag.getLongArray("Windows"))
            m.windows.add(window);
        CompoundTag seen = tag.getCompound("Machines");
        for (String key : seen.getAllKeys())
            m.machines.put(key, seen.getInt(key));
        m.ticks = tag.getLong("Ticks");
        return m;
    }

    private static void loadDocks(ListTag rows, Map<BlockPos, Map<Object, Long>> into) {
        for (Tag each : rows) {
            Map<Object, Long> items = new HashMap<>();
            loadItems((CompoundTag) each, items);
            into.put(BlockPos.of(((CompoundTag) each).getLong("DockPos")), items);
        }
    }

    private static ListTag saveDocks(Map<BlockPos, Map<Object, Long>> docks) {
        ListTag rows = new ListTag();
        docks.forEach((pos, items) -> {
            CompoundTag row = saveItems(items);
            row.putLong("DockPos", pos.asLong());
            rows.add(row);
        });
        return rows;
    }

    static CompoundTag saveItems(Map<Object, Long> items) {
        CompoundTag tag = new CompoundTag();
        items.forEach((key, count) -> tag.putLong(key instanceof Fluid fluid
            ? FLUID + BuiltInRegistries.FLUID.getKey(fluid)
            : BuiltInRegistries.ITEM.getKey((Item) key).toString(), count));
        return tag;
    }

    static void loadItems(CompoundTag tag, Map<Object, Long> items) {
        for (String key : tag.getAllKeys()) {
            boolean fluid = key.startsWith(FLUID);
            ResourceLocation id = ResourceLocation.tryParse(fluid ? key.substring(FLUID.length()) : key);
            if (id == null || key.equals(DOCK_POS))
                continue;
            if (fluid && BuiltInRegistries.FLUID.containsKey(id))
                items.put(BuiltInRegistries.FLUID.get(id), tag.getLong(key));
            else if (!fluid && BuiltInRegistries.ITEM.containsKey(id))
                items.put(BuiltInRegistries.ITEM.get(id), tag.getLong(key));
        }
    }

    static int[] boxToArray(BoundingBox box) {
        return new int[] {box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()};
    }

    @Nullable
    static BoundingBox boxFromArray(int[] a) {
        return a.length == 6 ? new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]) : null;
    }
}
