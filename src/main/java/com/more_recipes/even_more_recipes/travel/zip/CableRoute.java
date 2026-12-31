package com.more_recipes.even_more_recipes.travel.zip;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A ride fixed at its start: the anchors it passes and the speed of each span. */
public record CableRoute(List<BlockPos> nodes, float[] speeds, boolean[] steel) {

    public static final int MAX_SPANS = 16;
    /** A span this steep (drop over length) runs by gravity. */
    public static final double GRAVITY_SLOPE = 1.0 / 32;
    public static final float PULLEY_SPEED = 0.5f;
    public static final float WINCH_MAX_SPEED = 2;

    /** Speed from {@code a} to {@code b} in blocks per tick, 0 when the rider cannot get there. */
    static float speed(Level level, BlockPos a, BlockPos b, boolean steel, boolean powered) {
        double slope = (a.getY() - b.getY()) / CableMath.length(a, b);
        float speed = slope >= GRAVITY_SLOPE ? (float) Mth.clamp(0.3 + 2 * slope, 0.3, steel ? 1.5 : 1.0) : 0;
        speed = Math.max(speed, winchSpeed(level, b));
        return powered ? Math.max(speed, PULLEY_SPEED) : speed;
    }

    /** The speed of the fastest running winch beside {@code anchor}, which hauls riders towards it. */
    static float winchSpeed(Level level, BlockPos anchor) {
        float best = 0;
        for (Direction side : Direction.values())
            if (level.getBlockEntity(anchor.relative(side)) instanceof CableWinchBlockEntity winch
                    && Math.abs(winch.getSpeed()) >= CableWinchBlockEntity.MIN_RPM)
                best = Math.max(best, Math.min(WINCH_MAX_SPEED, Math.abs(winch.getSpeed()) / CableWinchBlockEntity.RPM_PER_SPEED));
        return best;
    }

    /**
     * From the anchor at {@code start}, takes the rideable cable closest to {@code heading} and carries on through the
     * anchors beyond while the line does not turn back. Cargo only takes loaded spans and stops at the first other
     * Package Runner. Returns null when no cable can be ridden.
     */
    public static CableRoute find(Level level, BlockPos start, Vec3 heading, boolean powered, boolean cargo) {
        return find(level, start, heading, powered, cargo, null);
    }

    /** As above, never taking the cable back to {@code from}. A rider's route also ends at a Cable Junction. */
    public static CableRoute find(Level level, BlockPos start, Vec3 heading, boolean powered, boolean cargo, BlockPos from) {
        List<BlockPos> nodes = new ArrayList<>(List.of(start));
        float[] speeds = new float[MAX_SPANS];
        boolean[] steel = new boolean[MAX_SPANS];
        Vec3 direction = new Vec3(heading.x, 0, heading.z).normalize();
        while (nodes.size() <= MAX_SPANS) {
            BlockPos here = nodes.getLast();
            if (!(level.getBlockEntity(here) instanceof CableAnchorBlockEntity anchor))
                break;
            boolean first = nodes.size() == 1;
            BlockPos best = null;
            double bestScore = first ? -2 : 0.01;
            float bestSpeed = 0;
            boolean bestSteel = false;
            for (CableAnchorBlockEntity.Link link : anchor.links()) {
                BlockPos next = here.offset(link.offset());
                if (nodes.contains(next) || next.equals(from) || cargo && !level.isLoaded(next)
                        || !(level.getBlockEntity(next) instanceof CableAnchorBlockEntity other) || other.linkTo(here) == null)
                    continue;
                double score = new Vec3(link.offset().getX(), 0, link.offset().getZ()).normalize().dot(direction);
                float speed = speed(level, here, next, link.steel(), powered);
                if (speed > 0 && score > bestScore) {
                    best = next;
                    bestScore = score;
                    bestSpeed = speed;
                    bestSteel = link.steel();
                }
            }
            if (best == null)
                break;
            speeds[nodes.size() - 1] = bestSpeed;
            steel[nodes.size() - 1] = bestSteel;
            direction = new Vec3(best.getX() - here.getX(), 0, best.getZ() - here.getZ()).normalize();
            nodes.add(best);
            if (cargo && PackageRunnerBlockEntity.beside(level, best) != null)
                break;
            if (!cargo && level.getBlockState(best).getBlock() instanceof CableJunctionBlock)
                break;
        }
        return nodes.size() < 2 ? null : new CableRoute(nodes, speeds, steel);
    }
}
