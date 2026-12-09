package com.more_recipes.even_more_recipes.fluids.crude;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * The oil under one chunk. {@code capacityBuckets} 0 means no deposit. {@code remainingMb} counts down as wells pump;
 * at 0 the deposit still trickles ({@link OilDeposits#TRICKLE}).
 */
public record OilDeposit(int capacityBuckets, long remainingMb, boolean sour, float richness) {

    public static final OilDeposit NONE = new OilDeposit(0, 0, false, 1f);

    public static final Codec<OilDeposit> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.fieldOf("capacity").forGetter(OilDeposit::capacityBuckets),
        Codec.LONG.fieldOf("remaining").forGetter(OilDeposit::remainingMb),
        Codec.BOOL.fieldOf("sour").forGetter(OilDeposit::sour),
        Codec.FLOAT.fieldOf("richness").forGetter(OilDeposit::richness)).apply(i, OilDeposit::new));

    public boolean exists() {
        return capacityBuckets > 0;
    }

    public boolean depleted() {
        return exists() && remainingMb <= 0;
    }

    /** Size class for the Surveyor: 0 none, 1 small (under 150 B), 2 medium (under 300), 3 large (under 450), 4 huge. */
    public int sizeClass() {
        if (capacityBuckets <= 0) return 0;
        if (capacityBuckets < 150) return 1;
        if (capacityBuckets < 300) return 2;
        if (capacityBuckets < 450) return 3;
        return 4;
    }
}
