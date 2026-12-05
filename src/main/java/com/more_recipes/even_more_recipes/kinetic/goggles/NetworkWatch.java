package com.more_recipes.even_more_recipes.kinetic.goggles;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkHistory;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Snapshot;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The server's list of kinetic networks that some player is looking at through Kinetic Goggles. Only watched
 * networks are ever measured: a watch request creates (or refreshes) the entry for the block's current network id,
 * and a level tick event samples each entry once per {@value #SAMPLE_TICKS} ticks into its own
 * {@link KineticNetworkHistory}. An entry that nobody has asked for during {@value #EXPIRE_TICKS} ticks is dropped,
 * and so is one whose block no longer belongs to that network (networks merge and split, so the id is the key and a
 * stale entry just goes away).
 */
public final class NetworkWatch {

    public static final int SAMPLE_TICKS = 20;
    public static final int EXPIRE_TICKS = 200;
    /** Samples shown on the graph: one minute. */
    public static final int WINDOW = 60;
    public static final int TOP_CONSUMERS = 3;

    /** One watched network: its history, the last time a player asked about it, and a member to measure it from. */
    public static final class Entry {
        public final long networkId;
        public final KineticNetworkHistory history = new KineticNetworkHistory();
        public BlockPos member;
        public long lastWatch;
        public long lastSample;
        public Snapshot snapshot = Snapshot.EMPTY;

        Entry(long networkId, BlockPos member) {
            this.networkId = networkId;
            this.member = member;
        }
    }

    private static final Map<ResourceKey<Level>, Map<Long, Entry>> WATCHED = new HashMap<>();

    private NetworkWatch() {}

    /** The watched networks of a level (live map; empty when none). */
    public static Map<Long, Entry> entries(ServerLevel level) {
        return WATCHED.getOrDefault(level.dimension(), Map.of());
    }

    public static void clear() {
        WATCHED.clear();
    }

    /**
     * A player is looking at the block at {@code pos}: watch its network (and take a first sample if it is new).
     * Returns null when the block is not a kinetic block entity in a network.
     */
    public static Entry watch(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof KineticBlockEntity be) || !be.hasNetwork())
            return null;
        long now = level.getGameTime();
        Map<Long, Entry> map = WATCHED.computeIfAbsent(level.dimension(), key -> new HashMap<>());
        Entry entry = map.get(be.network);
        if (entry == null) {
            entry = new Entry(be.network, pos);
            map.put(be.network, entry);
            sample(entry, be, now);
        }
        entry.member = pos;
        entry.lastWatch = now;
        return entry;
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        Map<Long, Entry> map = WATCHED.get(level.dimension());
        if (map == null || map.isEmpty())
            return;
        long now = level.getGameTime();
        for (Iterator<Entry> it = map.values().iterator(); it.hasNext();) {
            Entry entry = it.next();
            if (now - entry.lastWatch > EXPIRE_TICKS) {
                it.remove();
                continue;
            }
            if (now - entry.lastSample < SAMPLE_TICKS || !level.isLoaded(entry.member))
                continue;
            if (!(level.getBlockEntity(entry.member) instanceof KineticBlockEntity be) || !be.hasNetwork()
                || be.network != entry.networkId) {
                it.remove();
                continue;
            }
            sample(entry, be, now);
        }
    }

    private static void sample(Entry entry, KineticBlockEntity member, long now) {
        Snapshot full = KineticNetworkStats.snapshot(member);
        entry.snapshot = new Snapshot(full.capacity(), full.stress(), full.size(), full.sources(), full.rpm(),
            full.overstressed(), full.stored(), full.storage(), full.accumulators(),
            full.topConsumers().stream().limit(TOP_CONSUMERS).toList());
        entry.history.add(full.capacity(), full.stress());
        entry.lastSample = now;
    }
}
