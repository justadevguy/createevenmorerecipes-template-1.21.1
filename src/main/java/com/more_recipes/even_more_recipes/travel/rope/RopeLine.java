package com.more_recipes.even_more_recipes.travel.rope;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlockEntity;
import com.more_recipes.even_more_recipes.travel.zip.CableMath;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A chain of Support Towers as a closed loop. A loop distance {@code s} in [0, 2 x length) goes out from the first tower
 * (s below length) and back again, the two directions hanging either side of the cable.
 */
public final class RopeLine {

    public static final int MAX_SPANS = 32;
    public static final double SIDE = 0.75;

    private final List<BlockPos> nodes;
    private final boolean[] steel;
    private final double[] distances;

    private RopeLine(List<BlockPos> nodes, boolean[] steel) {
        this.nodes = nodes;
        this.steel = steel;
        distances = new double[nodes.size()];
        for (int i = 1; i < distances.length; i++)
            distances[i] = distances[i - 1] + CableMath.length(nodes.get(i - 1), nodes.get(i));
    }

    /**
     * Follows the cables from the end tower at {@code start}; null when that is not the end of a line. Where the line runs
     * into unloaded chunks, {@code previous} (the line as last seen) is trusted.
     */
    public static RopeLine find(Level level, BlockPos start, RopeLine previous, int maxSpans) {
        if (!(level.getBlockEntity(start) instanceof SupportTowerBlockEntity first) || first.links().size() != 1)
            return null;
        List<BlockPos> nodes = new ArrayList<>(List.of(start));
        boolean[] steel = new boolean[maxSpans];
        while (nodes.size() <= maxSpans) {
            BlockPos here = nodes.getLast();
            if (!(level.getBlockEntity(here) instanceof SupportTowerBlockEntity tower))
                break;
            BlockPos next = null;
            for (CableAnchorBlockEntity.Link link : tower.links()) {
                BlockPos other = here.offset(link.offset());
                if (nodes.contains(other))
                    continue;
                if (!level.isLoaded(other)) {
                    if (previous != null && previous.nodes.getFirst().equals(start) && previous.nodes.contains(other))
                        return previous;
                    continue;
                }
                if (level.getBlockEntity(other) instanceof SupportTowerBlockEntity far && far.linkTo(here) != null) {
                    next = other;
                    steel[nodes.size() - 1] = link.steel();
                    break;
                }
            }
            if (next == null)
                break;
            nodes.add(next);
        }
        return nodes.size() < 2 ? null : new RopeLine(nodes, steel);
    }

    public List<BlockPos> nodes() {
        return nodes;
    }

    public double length() {
        return distances[distances.length - 1];
    }

    public double loop() {
        return 2 * length();
    }

    /** Distance along the line of node {@code i}. */
    public double distance(int i) {
        return distances[i];
    }

    /** The tower nearest to loop distance {@code s}. */
    public BlockPos nodeAt(double s) {
        s = wrap(s, loop());
        double d = s <= length() ? s : loop() - s;
        int best = 0;
        for (int i = 1; i < distances.length; i++)
            if (Math.abs(distances[i] - d) < Math.abs(distances[best] - d))
                best = i;
        return nodes.get(best);
    }

    public boolean allSteel() {
        for (int i = 0; i < nodes.size() - 1; i++)
            if (!steel[i])
                return false;
        return true;
    }

    public static double wrap(double s, double loop) {
        s %= loop;
        return s < 0 ? s + loop : s;
    }

    private int span(double d) {
        for (int i = 0; i < nodes.size() - 2; i++)
            if (d < distances[i + 1])
                return i;
        return nodes.size() - 2;
    }

    /** Where a carrier at loop distance {@code s} meets the cable, in the frame of the first tower. */
    public Vec3 point(double s) {
        s = wrap(s, loop());
        boolean out = s < length();
        double d = out ? s : loop() - s;
        int i = span(d);
        BlockPos a = nodes.get(i), b = nodes.get(i + 1);
        double t = Math.clamp((d - distances[i]) / (distances[i + 1] - distances[i]), 0, 1);
        Vec3 side = new Vec3(a.getZ() - b.getZ(), 0, b.getX() - a.getX()).normalize().scale(out ? SIDE : -SIDE);
        return CableMath.point(a, b, steel[i], t).add(side);
    }

    /** Direction of travel at loop distance {@code s}. */
    public Vec3 heading(double s) {
        s = wrap(s, loop());
        boolean out = s < length();
        int i = span(out ? s : loop() - s);
        Vec3 along = Vec3.atLowerCornerOf(nodes.get(i + 1).subtract(nodes.get(i))).normalize();
        return out ? along : along.scale(-1);
    }

    /** Whether the span under loop distance {@code s} still has its cable. */
    public boolean intact(Level level, double s) {
        s = wrap(s, loop());
        int i = span(s < length() ? s : loop() - s);
        BlockPos a = nodes.get(i);
        return !level.isLoaded(a)
            || level.getBlockEntity(a) instanceof CableAnchorBlockEntity anchor && anchor.linkTo(nodes.get(i + 1)) != null;
    }

    public void write(CompoundTag tag) {
        tag.putLongArray("Nodes", nodes.stream().mapToLong(BlockPos::asLong).toArray());
        byte[] bits = new byte[nodes.size() - 1];
        for (int i = 0; i < bits.length; i++)
            bits[i] = (byte) (steel[i] ? 1 : 0);
        tag.putByteArray("Steel", bits);
    }

    public static RopeLine read(CompoundTag tag) {
        long[] packed = tag.getLongArray("Nodes");
        byte[] bits = tag.getByteArray("Steel");
        if (packed.length < 2 || bits.length != packed.length - 1)
            return null;
        List<BlockPos> nodes = new ArrayList<>(packed.length);
        for (long pos : packed)
            nodes.add(BlockPos.of(pos));
        boolean[] steel = new boolean[bits.length];
        for (int i = 0; i < bits.length; i++)
            steel[i] = bits[i] != 0;
        return new RopeLine(nodes, steel);
    }
}
