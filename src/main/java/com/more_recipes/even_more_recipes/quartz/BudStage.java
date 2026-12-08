package com.more_recipes.even_more_recipes.quartz;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

/** The four growth blocks of a quartz type, as on vanilla amethyst: small, medium, large bud and cluster. */
public enum BudStage {
    SMALL(3, 4, 1),
    MEDIUM(4, 3, 2),
    LARGE(5, 3, 4),
    CLUSTER(7, 3, 5);

    /** Vanilla {@code AmethystClusterBlock} size and offset. */
    public final int height;
    public final int offset;
    /** Vanilla light level. */
    public final int light;

    BudStage(int height, int offset, int light) {
        this.height = height;
        this.offset = offset;
        this.light = light;
    }

    /** The block id of this stage of a type: {@code small_<p>_bud}, {@code medium_<p>_bud}, ..., {@code <p>_cluster}. */
    public String blockId(QuartzType type) {
        return this == CLUSTER ? type.prefix() + "_cluster"
            : name().toLowerCase(Locale.ROOT) + "_" + type.prefix() + "_bud";
    }

    /** The next stage, or null for the cluster. */
    public @Nullable BudStage next() {
        return this == CLUSTER ? null : values()[ordinal() + 1];
    }
}
