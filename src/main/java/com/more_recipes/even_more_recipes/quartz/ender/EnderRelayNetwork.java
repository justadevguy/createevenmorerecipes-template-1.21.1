package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;

import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The loaded Ender Relays of each level (dimension), by frequency: block positions only, so nothing here keeps an
 * unloaded block entity alive. Lookups resolve each position to the loaded relay standing there and drop stale
 * entries, as {@code WirelessNetwork} does for transmitters. Server side only; levels are weak keys. Senders and
 * receivers share one list per frequency (a relay is a sender while it is powered by redstone).
 */
public final class EnderRelayNetwork {

    private static final Map<Level, Map<Couple<Frequency>, Set<BlockPos>>> RELAYS = new WeakHashMap<>();

    private EnderRelayNetwork() {}

    private static Map<Couple<Frequency>, Set<BlockPos>> in(Level level) {
        return RELAYS.computeIfAbsent(level, l -> new HashMap<>());
    }

    public static void add(Level level, Couple<Frequency> key, BlockPos pos) {
        if (level == null || level.isClientSide)
            return;
        in(level).computeIfAbsent(key, k -> new LinkedHashSet<>()).add(pos.immutable());
    }

    public static void remove(Level level, Couple<Frequency> key, BlockPos pos) {
        if (level == null || level.isClientSide)
            return;
        Map<Couple<Frequency>, Set<BlockPos>> map = in(level);
        Set<BlockPos> set = map.get(key);
        if (set == null)
            return;
        set.remove(pos);
        if (set.isEmpty())
            map.remove(key);
    }

    /** The loaded relays on {@code key} (in registration order), pruning positions that no longer hold one on it. */
    public static List<EnderRelayBlockEntity> on(Level level, Couple<Frequency> key) {
        Map<Couple<Frequency>, Set<BlockPos>> map = in(level);
        Set<BlockPos> set = map.get(key);
        if (set == null)
            return List.of();
        List<EnderRelayBlockEntity> found = new ArrayList<>(set.size());
        for (Iterator<BlockPos> it = set.iterator(); it.hasNext();) {
            BlockPos pos = it.next();
            if (!level.isLoaded(pos))
                continue;
            if (level.getBlockEntity(pos) instanceof EnderRelayBlockEntity relay && !relay.isRemoved() && key.equals(relay.frequency()))
                found.add(relay);
            else
                it.remove();
        }
        if (set.isEmpty())
            map.remove(key);
        return found;
    }
}
