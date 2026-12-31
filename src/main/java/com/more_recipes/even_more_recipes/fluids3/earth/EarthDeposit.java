package com.more_recipes.even_more_recipes.fluids3.earth;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * What lies under one chunk besides oil: an aquifer (a kind of groundwater that recharges slowly) and a geothermal field.
 * {@code aquifer} is the {@link AquiferType} ordinal or -1; {@code remainingMb} is the water in the aquifer as of
 * {@code stamp} (game time), see {@link EarthDeposits#drain}; {@code geo} is the {@link GeoKind} ordinal (0 none).
 */
public record EarthDeposit(int aquifer, long capacityMb, long remainingMb, long stamp, float richness, int geo, float geoRichness) {

    public static final EarthDeposit NONE = new EarthDeposit(-1, 0, 0, 0, 1f, 0, 1f);

    public static final Codec<EarthDeposit> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.fieldOf("aquifer").forGetter(EarthDeposit::aquifer),
        Codec.LONG.fieldOf("capacity").forGetter(EarthDeposit::capacityMb),
        Codec.LONG.fieldOf("remaining").forGetter(EarthDeposit::remainingMb),
        Codec.LONG.fieldOf("stamp").forGetter(EarthDeposit::stamp),
        Codec.FLOAT.fieldOf("richness").forGetter(EarthDeposit::richness),
        Codec.INT.fieldOf("geo").forGetter(EarthDeposit::geo),
        Codec.FLOAT.fieldOf("geo_richness").forGetter(EarthDeposit::geoRichness)).apply(i, EarthDeposit::new));

    public boolean hasAquifer() {
        return aquifer >= 0 && capacityMb > 0;
    }

    public boolean hasGeo() {
        return geo > 0;
    }

    public AquiferType aquiferType() {
        return AquiferType.byOrdinal(aquifer);
    }

    public GeoKind geoKind() {
        return GeoKind.byOrdinal(geo);
    }

    public EarthDeposit withWater(long remaining, long newStamp) {
        return new EarthDeposit(aquifer, capacityMb, remaining, newStamp, richness, geo, geoRichness);
    }

    /** The kinds of groundwater (the fluid a well gives and the weight of the kind in the roll). */
    public enum AquiferType {
        FRESH("artesian_water", 30, 'f'), HARD("hard_water", 25, 'h'), WARM("warm_water", 14, 'w'),
        BRINE("deep_brine", 12, 'b'), SULFUR("sulfur_water", 10, 's'), CARBONIC("carbonic_water", 9, 'c');

        public final String fluidId;
        public final int weight;
        /** Letter in the Seismic Surveyor's report. */
        public final char letter;

        AquiferType(String fluidId, int weight, char letter) {
            this.fluidId = fluidId;
            this.weight = weight;
            this.letter = letter;
        }

        public static AquiferType byOrdinal(int i) {
            return values()[Math.max(0, Math.min(i, values().length - 1))];
        }
    }

    /** Geothermal fields: none, liquid (Geothermal Brine), dry steam, sour steam (Fumarole Gas). */
    public enum GeoKind {
        NONE(null), BRINE("geothermal_brine"), STEAM("geothermal_steam"), SOUR_STEAM("fumarole_gas");

        public final String fluidId;

        GeoKind(String fluidId) {
            this.fluidId = fluidId;
        }

        public static GeoKind byOrdinal(int i) {
            return values()[Math.max(0, Math.min(i, values().length - 1))];
        }
    }
}
