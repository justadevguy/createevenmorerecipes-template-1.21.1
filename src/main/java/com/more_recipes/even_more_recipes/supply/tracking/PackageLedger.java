package com.more_recipes.even_more_recipes.supply.tracking;

import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every tracked package's record and the priority rules of the world. Kept on the overworld. Oldest records are dropped
 * above {@value #MAX_RECORDS}; each keeps its first event and the newest {@value #MAX_EVENTS}.
 */
public class PackageLedger extends SavedData {

    public static final int MAX_RECORDS = 2000;
    public static final int MAX_EVENTS = 12;
    public static final int MAX_RULES = 32;
    /** Ticks without an event before a package still in transit counts as overdue (10 minutes). */
    public static final long OVERDUE = 12000;
    private static final int SUMMARY_KINDS = 4;
    private static final String ID = "createevenmorerecipes_packages";

    public enum Status {
        IN_TRANSIT, DELIVERED, RECOVERED, RELEASED
    }

    public record Event(long time, String key, String place) {}

    /** A shipment. {@code items}: up to four "item id" entries with counts; {@code total}: all items inside. */
    public static class Shipment {
        public final int number;
        public String address = "";
        public final List<String> items = new ArrayList<>();
        public final List<Integer> counts = new ArrayList<>();
        public int total;
        public int priority;
        public Status status = Status.IN_TRANSIT;
        public final List<Event> events = new ArrayList<>();

        private Shipment(int number) {
            this.number = number;
        }

        public long updated() {
            return events.isEmpty() ? 0 : events.getLast().time();
        }

        public boolean overdue(long now) {
            return status == Status.IN_TRANSIT && now - updated() >= OVERDUE;
        }

        public void describe(ItemStack box) {
            address = PackageItem.getAddress(box);
            items.clear();
            counts.clear();
            total = 0;
            ItemStackHandler contents = PackageItem.getContents(box);
            Map<String, Integer> kinds = new LinkedHashMap<>();
            for (int slot = 0; slot < contents.getSlots(); slot++) {
                ItemStack stack = contents.getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                kinds.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount(), Integer::sum);
                total += stack.getCount();
            }
            kinds.entrySet().stream().limit(SUMMARY_KINDS).forEach(e -> {
                items.add(e.getKey());
                counts.add(e.getValue());
            });
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("N", number);
            tag.putString("Address", address);
            ListTag list = new ListTag();
            for (int i = 0; i < items.size(); i++) {
                CompoundTag row = new CompoundTag();
                row.putString("Item", items.get(i));
                row.putInt("Count", counts.get(i));
                list.add(row);
            }
            tag.put("Items", list);
            tag.putInt("Total", total);
            tag.putInt("Priority", priority);
            tag.putInt("Status", status.ordinal());
            ListTag history = new ListTag();
            for (Event event : events) {
                CompoundTag row = new CompoundTag();
                row.putLong("Time", event.time());
                row.putString("Key", event.key());
                row.putString("Place", event.place());
                history.add(row);
            }
            tag.put("Events", history);
            return tag;
        }

        static Shipment load(CompoundTag tag) {
            Shipment s = new Shipment(tag.getInt("N"));
            s.address = tag.getString("Address");
            for (Tag each : tag.getList("Items", Tag.TAG_COMPOUND)) {
                CompoundTag row = (CompoundTag) each;
                s.items.add(row.getString("Item"));
                s.counts.add(row.getInt("Count"));
            }
            s.total = tag.getInt("Total");
            s.priority = tag.getInt("Priority");
            s.status = Status.values()[Math.floorMod(tag.getInt("Status"), Status.values().length)];
            for (Tag each : tag.getList("Events", Tag.TAG_COMPOUND)) {
                CompoundTag row = (CompoundTag) each;
                s.events.add(new Event(row.getLong("Time"), row.getString("Key"), row.getString("Place")));
            }
            return s;
        }
    }

    /** Packages whose address matches {@code pattern} get priority {@code level} (1 to 3) when they are packed. */
    public record Rule(String pattern, int level) {}

    private final LinkedHashMap<Integer, Shipment> shipments = new LinkedHashMap<>();
    private final List<Rule> rules = new ArrayList<>();
    private int nextNumber = 1;

    public static PackageLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(PackageLedger::new, PackageLedger::load, (DataFixTypes) null), ID);
    }

    public Shipment shipment(int number) {
        return shipments.get(number);
    }

    public Shipment create() {
        Shipment shipment = new Shipment(nextNumber++);
        shipments.put(shipment.number, shipment);
        while (shipments.size() > MAX_RECORDS)
            shipments.remove(shipments.keySet().iterator().next());
        setDirty();
        return shipment;
    }

    public void event(Shipment shipment, long time, String key, String place) {
        shipment.events.add(new Event(time, key, place));
        if (shipment.events.size() > MAX_EVENTS)
            shipment.events.remove(1);
        setDirty();
    }

    /** The shipments with the latest events first. */
    public List<Shipment> recent(int limit) {
        List<Shipment> all = new ArrayList<>(shipments.values());
        all.sort((a, b) -> Long.compare(b.updated(), a.updated()));
        return all.size() > limit ? all.subList(0, limit) : all;
    }

    /** Overdue shipments, the longest waiting first. */
    public List<Shipment> overdue(long now, int limit) {
        List<Shipment> late = new ArrayList<>();
        for (Shipment shipment : shipments.values())
            if (shipment.overdue(now))
                late.add(shipment);
        late.sort((a, b) -> Long.compare(a.updated(), b.updated()));
        return late.size() > limit ? late.subList(0, limit) : late;
    }

    public List<Rule> rules() {
        return rules;
    }

    /** The highest level of the rules matching this address, 0 = none. */
    public int priorityFor(String address) {
        int level = 0;
        if (address.isBlank())
            return level;
        for (Rule rule : rules)
            if (rule.level() > level && PackageItem.matchAddress(address, rule.pattern()))
                level = rule.level();
        return level;
    }

    public void setRule(String pattern, int level) {
        rules.removeIf(rule -> rule.pattern().equals(pattern));
        if (level > 0 && !pattern.isBlank() && rules.size() < MAX_RULES)
            rules.add(new Rule(pattern, Math.min(3, level)));
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Next", nextNumber);
        ListTag list = new ListTag();
        shipments.values().forEach(s -> list.add(s.save()));
        tag.put("Shipments", list);
        ListTag ruleList = new ListTag();
        for (Rule rule : rules) {
            CompoundTag row = new CompoundTag();
            row.putString("Pattern", rule.pattern());
            row.putInt("Level", rule.level());
            ruleList.add(row);
        }
        tag.put("Rules", ruleList);
        return tag;
    }

    private static PackageLedger load(CompoundTag tag, HolderLookup.Provider registries) {
        PackageLedger ledger = new PackageLedger();
        ledger.nextNumber = Math.max(1, tag.getInt("Next"));
        for (Tag each : tag.getList("Shipments", Tag.TAG_COMPOUND)) {
            Shipment s = Shipment.load((CompoundTag) each);
            ledger.shipments.put(s.number, s);
        }
        for (Tag each : tag.getList("Rules", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) each;
            ledger.rules.add(new Rule(row.getString("Pattern"), row.getInt("Level")));
        }
        return ledger;
    }
}
