package com.more_recipes.even_more_recipes.fluids.drilling;

import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Oil Expansion: the deep oil under one chunk and the state of the well there. {@code capacityBuckets} 0 means no deep
 * reservoir ({@code drilled} and {@code cased} are still kept: a well can be drilled into a shallow deposit).
 * {@code depth}, {@code drilled} and {@code cased} are in metres, {@code pressureBar} is the virgin pressure.
 */
public record DeepReservoir(int capacityBuckets, long remainingMb, int depth, int pressureBar, boolean sour, float richness,
                            int drilled, int cased, boolean perforated, boolean gushing) {

    public static final DeepReservoir NONE = new DeepReservoir(0, 0, 0, 0, false, 1f, 0, 0, false, false);
    /** A reservoir flows by itself while its pressure is at least this share of its depth (bar per metre). */
    public static final double FLOW_SHARE = 0.75;
    /** The share of the virgin pressure left in an empty reservoir. */
    public static final double EMPTY_PRESSURE = 0.4;

    public static final Codec<DeepReservoir> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.fieldOf("capacity").forGetter(DeepReservoir::capacityBuckets),
        Codec.LONG.fieldOf("remaining").forGetter(DeepReservoir::remainingMb),
        Codec.INT.fieldOf("depth").forGetter(DeepReservoir::depth),
        Codec.INT.fieldOf("pressure").forGetter(DeepReservoir::pressureBar),
        Codec.BOOL.fieldOf("sour").forGetter(DeepReservoir::sour),
        Codec.FLOAT.fieldOf("richness").forGetter(DeepReservoir::richness),
        Codec.INT.optionalFieldOf("drilled", 0).forGetter(DeepReservoir::drilled),
        Codec.INT.optionalFieldOf("cased", 0).forGetter(DeepReservoir::cased),
        Codec.BOOL.optionalFieldOf("perforated", false).forGetter(DeepReservoir::perforated),
        Codec.BOOL.optionalFieldOf("gushing", false).forGetter(DeepReservoir::gushing)).apply(i, DeepReservoir::new));

    public boolean exists() {
        return capacityBuckets > 0;
    }

    /** True once the well reaches the reservoir and its casing is perforated. */
    public boolean accessible() {
        return exists() && drilled >= depth && perforated;
    }

    /** The pressure now: it falls as the reservoir empties. */
    public int currentBar() {
        if (!exists())
            return 0;
        double left = remainingMb / (capacityBuckets * 1000.0);
        return (int) Math.round(pressureBar * (EMPTY_PRESSURE + (1 - EMPTY_PRESSURE) * left));
    }

    /** True while the reservoir can push oil to the surface on its own. */
    public boolean flows() {
        return exists() && remainingMb > 0 && currentBar() >= depth * FLOW_SHARE;
    }

    public DeepReservoir withRemaining(long value) {
        return new DeepReservoir(capacityBuckets, value, depth, pressureBar, sour, richness, drilled, cased, perforated, gushing);
    }

    public DeepReservoir withDrilled(int metres) {
        return new DeepReservoir(capacityBuckets, remainingMb, depth, pressureBar, sour, richness, metres, cased, perforated, gushing);
    }

    public DeepReservoir withCased(int metres) {
        return new DeepReservoir(capacityBuckets, remainingMb, depth, pressureBar, sour, richness, drilled, metres, perforated, gushing);
    }

    public DeepReservoir withPerforated() {
        return new DeepReservoir(capacityBuckets, remainingMb, depth, pressureBar, sour, richness, drilled, cased, true, gushing);
    }

    public DeepReservoir withGushing(boolean value) {
        return new DeepReservoir(capacityBuckets, remainingMb, depth, pressureBar, sour, richness, drilled, cased, perforated, value);
    }

    /** The reservoir in the form the Pumpjack and the goggles use. */
    public OilDeposit asDeposit() {
        return new OilDeposit(capacityBuckets, remainingMb, sour, richness);
    }
}
