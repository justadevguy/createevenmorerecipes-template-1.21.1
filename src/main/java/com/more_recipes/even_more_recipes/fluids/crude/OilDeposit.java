package com.more_recipes.even_more_recipes.fluids.crude;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * The oil under one chunk. {@code capacityBuckets} 0 means no oil (there can still be a gas pocket). {@code remainingMb}
 * counts down as wells pump; at 0 the deposit still trickles ({@link OilDeposits#TRICKLE}). Oil Works adds {@code gasMb}
 * (the gas pocket left, mB, or -1 once emptied: a Gas Wellhead drains it; a sour deposit has sour gas) and {@code heavy} (the Pumpjack gives
 * Heavy Crude at 0.7x). Both default to 0 / false when missing from saved data.
 */
public record OilDeposit(int capacityBuckets, long remainingMb, boolean sour, float richness, long gasMb, boolean heavy) {

    public static final OilDeposit NONE = new OilDeposit(0, 0, false, 1f, 0, false);

    public static final Codec<OilDeposit> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.fieldOf("capacity").forGetter(OilDeposit::capacityBuckets),
        Codec.LONG.fieldOf("remaining").forGetter(OilDeposit::remainingMb),
        Codec.BOOL.fieldOf("sour").forGetter(OilDeposit::sour),
        Codec.FLOAT.fieldOf("richness").forGetter(OilDeposit::richness),
        Codec.LONG.optionalFieldOf("gas", 0L).forGetter(OilDeposit::gasMb),
        Codec.BOOL.optionalFieldOf("heavy", false).forGetter(OilDeposit::heavy)).apply(i, OilDeposit::new));

    /** An oil-only deposit (no gas, not heavy). */
    public OilDeposit(int capacityBuckets, long remainingMb, boolean sour, float richness) {
        this(capacityBuckets, remainingMb, sour, richness, 0, false);
    }

    public OilDeposit withRemaining(long remaining) {
        return new OilDeposit(capacityBuckets, remaining, sour, richness, gasMb, heavy);
    }

    public OilDeposit withGas(long gas) {
        return new OilDeposit(capacityBuckets, remainingMb, sour, richness, gas, heavy);
    }

    /** {@code gasMb} of a gas pocket that has been emptied (it still trickles, {@link OilDeposits#GAS_TRICKLE}). */
    public static final long GAS_DEPLETED = -1;

    /** True while a gas pocket has gas left. */
    public boolean hasGas() {
        return gasMb > 0;
    }

    /** True if the chunk has a gas pocket, full, part full or emptied. */
    public boolean hasGasPocket() {
        return gasMb != 0;
    }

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
