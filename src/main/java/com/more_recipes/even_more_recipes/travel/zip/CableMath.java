package com.more_recipes.even_more_recipes.travel.zip;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Geometry of a cable between two anchors. The renderer and the rides use the same curve, so riders stay on it. */
public final class CableMath {

    public static final int ROPE_SPAN = 32;
    public static final int STEEL_SPAN = 96;
    /** One cable item covers this many blocks of span. */
    public static final int BLOCKS_PER_ITEM = 8;

    private CableMath() {}

    public static int maxSpan(boolean steel) {
        return steel ? STEEL_SPAN : ROPE_SPAN;
    }

    public static double length(BlockPos a, BlockPos b) {
        return Math.sqrt(a.distSqr(b));
    }

    public static int cost(BlockPos a, BlockPos b) {
        return Math.max(1, (int) Math.ceil(length(a, b) / BLOCKS_PER_ITEM));
    }

    /** The point a fraction {@code t} of the way from the centre of {@code a} to the centre of {@code b}, with sag. */
    public static Vec3 point(BlockPos a, BlockPos b, boolean steel, double t) {
        double sag = Math.min(length(a, b) * (steel ? 0.01 : 0.025), steel ? 0.6 : 0.8);
        return Vec3.atCenterOf(a).lerp(Vec3.atCenterOf(b), t).add(0, -sag * 4 * t * (1 - t), 0);
    }
}
