package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.IdentityHashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * The server-side cache of Hydraulic networks: one {@link HydraulicNetwork} per connected group of lines and machines,
 * found by a breadth-first search the first time a member asks and kept until a block of the group (or next to it)
 * is placed, removed or changes state. Nothing here is persisted or runs on the client.
 */
public final class HydraulicNetworks {

    private static final Map<Level, Long2ObjectOpenHashMap<HydraulicNetwork>> LEVELS = new IdentityHashMap<>();

    private HydraulicNetworks() {}

    /** Called once from {@code Hydraulics.register}. */
    public static void init() {
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> LEVELS.clear());
    }

    /** The network the block at {@code pos} belongs to, or null on the client or when it is no hydraulic block. */
    @Nullable
    public static HydraulicNetwork get(Level level, BlockPos pos) {
        if (level.isClientSide)
            return null;
        Long2ObjectOpenHashMap<HydraulicNetwork> map = LEVELS.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>());
        HydraulicNetwork net = map.get(pos.asLong());
        if (net != null) {
            if (!net.needsRecheck(level.getGameTime()))
                return net;
            drop(map, pos.asLong());
        }
        net = HydraulicNetwork.build(level, pos);
        if (net == null)
            return null;
        for (long node : net.nodes())
            map.put(node, net);
        return net;
    }

    /** A block at {@code pos} changed: the networks it is in or touches are rebuilt on their next use. */
    public static void invalidate(Level level, BlockPos pos) {
        if (level.isClientSide)
            return;
        Long2ObjectOpenHashMap<HydraulicNetwork> map = LEVELS.get(level);
        if (map == null || map.isEmpty())
            return;
        drop(map, pos.asLong());
        for (Direction d : Direction.values())
            drop(map, pos.relative(d).asLong());
    }

    private static void drop(Long2ObjectOpenHashMap<HydraulicNetwork> map, long key) {
        HydraulicNetwork net = map.get(key);
        if (net == null)
            return;
        net.markStale();
        for (long node : net.nodes())
            if (map.get(node) == net)
                map.remove(node);
    }
}
