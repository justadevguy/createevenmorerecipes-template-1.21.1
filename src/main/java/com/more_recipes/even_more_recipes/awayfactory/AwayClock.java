package com.more_recipes.even_more_recipes.awayfactory;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * How long each Factory Ledger's factory has been away, saved with the world. A count only ever grows, by one second at a time, while
 * the Ledger's owner is online and <b>no</b> chunk of the factory ticks: closing the game, sleeping, {@code /time set} and a
 * half-loaded factory add nothing. The docks remember up to which count they were paid (beside the storage, in the same save), so a
 * world that lost its newest save after a crash is never paid twice.
 */
public class AwayClock extends SavedData {

    public static final int INTERVAL = 20;
    private static final String ID = "createevenmorerecipes_away_factories";

    /** One measured factory: where its Ledger stands, its area and the ticks it was away in total. */
    public static class Factory {
        public final ResourceKey<Level> dimension;
        public final BlockPos ledger;
        public final UUID owner;
        public final BoundingBox area;
        private long away;

        Factory(ResourceKey<Level> dimension, BlockPos ledger, UUID owner, BoundingBox area, long away) {
            this.dimension = dimension;
            this.ledger = ledger;
            this.owner = owner;
            this.area = area;
            this.away = away;
        }
    }

    private final Map<UUID, Factory> factories = new HashMap<>();

    public static AwayClock get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(AwayClock::new, AwayClock::load, (DataFixTypes) null), ID);
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % INTERVAL != 0 || server.getPlayerCount() == 0
            || !server.tickRateManager().runsNormally() && !server.tickRateManager().isSprinting())
            return;
        AwayClock clock = get(server);
        if (!clock.factories.isEmpty())
            clock.count(server, INTERVAL, id -> server.getPlayerList().getPlayer(id) != null);
    }

    /** Adds {@code ticks} to every factory that is fully away while its owner is online. */
    void count(MinecraftServer server, int ticks, Predicate<UUID> online) {
        for (Factory factory : factories.values()) {
            if (!online.test(factory.owner))
                continue;
            ServerLevel level = server.getLevel(factory.dimension);
            if (level == null || chunksTicking(level, factory.area, true))
                continue;
            factory.away += ticks;
            setDirty();
        }
    }

    /** True if any ({@code any}) or every chunk under the area ticks its blocks. */
    public static boolean chunksTicking(ServerLevel level, BoundingBox area, boolean any) {
        for (int x = area.minX() >> 4; x <= area.maxX() >> 4; x++)
            for (int z = area.minZ() >> 4; z <= area.maxZ() >> 4; z++)
                if (level.shouldTickBlocksAt(ChunkPos.asLong(x, z)) == any)
                    return any;
        return !any;
    }

    /** Ticks the factory was away since it was first measured. */
    public long away(UUID ledger) {
        Factory factory = factories.get(ledger);
        return factory == null ? 0 : factory.away;
    }

    /** Another Ledger whose area shares a block with this one, or null. Two Ledgers never measure the same machines. */
    @Nullable
    public Map.Entry<UUID, Factory> overlapping(UUID ledger, ResourceKey<Level> dimension, BoundingBox area) {
        for (Map.Entry<UUID, Factory> entry : factories.entrySet())
            if (!entry.getKey().equals(ledger) && entry.getValue().dimension.equals(dimension)
                && entry.getValue().area.intersects(area))
                return entry;
        return null;
    }

    /** Starts (or moves) the count of a Ledger; what was counted so far stays, so an old stamp never lies in the future. */
    public void register(UUID ledger, ResourceKey<Level> dimension, BlockPos pos, UUID owner, BoundingBox area) {
        factories.put(ledger, new Factory(dimension, pos.immutable(), owner, area, away(ledger)));
        setDirty();
    }

    public void forget(UUID ledger) {
        if (factories.remove(ledger) != null)
            setDirty();
    }

        /** Items one freight link holds before the sending factory counts as full. */
    public static final long FREIGHT_CAP = 3456;
    private final Map<UUID, Map<Object, Long>> freight = new HashMap<>();

    long freightRoom(UUID channel) {
        return FREIGHT_CAP - freight.getOrDefault(channel, Map.of()).values().stream().mapToLong(Long::longValue).sum();
    }

    void send(UUID channel, Item item, long count) {
        freight.computeIfAbsent(channel, c -> new HashMap<>()).merge(item, count, Long::sum);
        setDirty();
    }

    void deliver(UUID channel, IItemHandler storage) {
        Map<Object, Long> waiting = freight.get(channel);
        if (waiting == null)
            return;
        for (var entry : List.copyOf(waiting.entrySet())) {
            long left = entry.getValue();
            while (left > 0) {
                ItemStack stack = new ItemStack((Item) entry.getKey());
                stack.setCount((int) Math.min(left, stack.getMaxStackSize()));
                int sent = stack.getCount() - ItemHandlerHelper.insertItemStacked(storage, stack, false).getCount();
                if (sent == 0)
                    break;
                left -= sent;
                setDirty();
            }
            if (left > 0)
                waiting.put(entry.getKey(), left);
            else
                waiting.remove(entry.getKey());
        }
        if (waiting.isEmpty())
            freight.remove(channel);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        factories.forEach((id, factory) -> {
            CompoundTag row = new CompoundTag();
            row.putUUID("Id", id);
            row.putString("Dim", factory.dimension.location().toString());
            row.putLong("Ledger", factory.ledger.asLong());
            row.putUUID("Owner", factory.owner);
            row.putIntArray("Area", Measurement.boxToArray(factory.area));
            row.putLong("Away", factory.away);
            list.add(row);
        });
        tag.put("Factories", list);
        CompoundTag links = new CompoundTag();
        freight.forEach((id, items) -> links.put(id.toString(), Measurement.saveItems(items)));
        tag.put("Freight", links);
        return tag;
    }

    private static AwayClock load(CompoundTag tag, HolderLookup.Provider registries) {
        AwayClock clock = new AwayClock();
        for (Tag each : tag.getList("Factories", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) each;
            BoundingBox area = Measurement.boxFromArray(row.getIntArray("Area"));
            ResourceLocation dimension = ResourceLocation.tryParse(row.getString("Dim"));
            if (area != null && dimension != null && row.hasUUID("Id") && row.hasUUID("Owner"))
                clock.factories.put(row.getUUID("Id"), new Factory(ResourceKey.create(Registries.DIMENSION, dimension),
                    BlockPos.of(row.getLong("Ledger")), row.getUUID("Owner"), area, row.getLong("Away")));
        }
        CompoundTag links = tag.getCompound("Freight");
        for (String key : links.getAllKeys()) {
            Map<Object, Long> items = new HashMap<>();
            Measurement.loadItems(links.getCompound(key), items);
            clock.freight.put(UUID.fromString(key), items);
        }
        return clock;
    }
}
