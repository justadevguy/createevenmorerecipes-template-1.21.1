package com.more_recipes.even_more_recipes.kinetic.wireless;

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
 * The Kinetic Transmitters of each level, by frequency: block positions only, so nothing here keeps an unloaded block
 * entity alive. Lookups resolve each position to the loaded transmitter standing there (dropping stale entries), the
 * way Create's {@code RedstoneLinkNetworkHandler} drops dead links. Server side only; levels are weak keys, so an
 * unloaded level's map goes with it. Receivers are not listed here: each transmitter keeps the reports of the
 * receivers linked to it (see {@link KineticTransmitterBlockEntity#report}).
 */
public final class WirelessNetwork {

    /** How far a receiver hears a transmitter (between block centres, through {@code SableCompat.distanceSqr}). */
    public static final int RANGE = 256;

    private static final Map<Level, Map<Couple<Frequency>, Set<BlockPos>>> TRANSMITTERS = new WeakHashMap<>();

    private WirelessNetwork() {}

    private static Map<Couple<Frequency>, Set<BlockPos>> in(Level level) {
        return TRANSMITTERS.computeIfAbsent(level, l -> new HashMap<>());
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

    /** The loaded transmitters on {@code key}, pruning positions that no longer hold one on that frequency. */
    public static List<KineticTransmitterBlockEntity> on(Level level, Couple<Frequency> key) {
        Map<Couple<Frequency>, Set<BlockPos>> map = in(level);
        Set<BlockPos> set = map.get(key);
        if (set == null)
            return List.of();
        List<KineticTransmitterBlockEntity> found = new ArrayList<>(set.size());
        for (Iterator<BlockPos> it = set.iterator(); it.hasNext();) {
            BlockPos pos = it.next();
            if (!level.isLoaded(pos))
                continue;
            if (level.getBlockEntity(pos) instanceof KineticTransmitterBlockEntity transmitter && !transmitter.isRemoved()
                && transmitter.frequency().equals(key))
                found.add(transmitter);
            else
                it.remove();
        }
        if (set.isEmpty())
            map.remove(key);
        return found;
    }

    /** Every loaded transmitter in the level, whatever its frequency (the loop check walks them all). */
    public static List<KineticTransmitterBlockEntity> all(Level level) {
        List<KineticTransmitterBlockEntity> found = new ArrayList<>();
        for (Couple<Frequency> key : List.copyOf(in(level).keySet()))
            found.addAll(on(level, key));
        return found;
    }
}
