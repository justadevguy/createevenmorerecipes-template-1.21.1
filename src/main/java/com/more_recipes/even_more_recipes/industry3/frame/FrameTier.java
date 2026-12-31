package com.more_recipes.even_more_recipes.industry3.frame;

/**
 * The six segment tiers of a framework machine. Each has its own hard cap per structure, a body weight and the number
 * of special requirements one special segment counts for. Ids: {@code <id>_body}, {@code compressed_<id>_body},
 * {@code cast_iron_<id>_body}, {@code titanium_<id>_body}, {@code carbon_steel_<id>_body}, {@code cryosteel_<id>_body} (and {@code _special}).
 */
public enum FrameTier {
    /** Steel: the base tier. */
    STEEL("", 16, 1, 1, 64),
    /** Compressed (Blazesteel). */
    COMPRESSED("compressed_", 32, 4, 2, 64),
    /** Cast Iron: fewer, much heavier segments, and a longer run cycle. */
    CAST_IRON("cast_iron_", 24, 8, 3, 128),
    /** Titanium (Industry IV): a lighter, cheaper step between Compressed and the heavy tiers. */
    TITANIUM("titanium_", 24, 6, 2, 96),
    /** Carbon Steel (Industry IV): the heaviest segments, with the longest run cycle. */
    CARBON_STEEL("carbon_steel_", 20, 12, 4, 192),
    /** Cryosteel (Cryosteel chat 2): the heaviest and fastest segments, the longest run cycle of all. */
    CRYOSTEEL("cryosteel_", 16, 16, 5, 256);

    private final String prefix;
    private final int cap;
    private final int weight;
    private final int specialValue;
    private final int maxRuns;

    FrameTier(String prefix, int cap, int weight, int specialValue, int maxRuns) {
        this.prefix = prefix;
        this.cap = cap;
        this.weight = weight;
        this.specialValue = specialValue;
        this.maxRuns = maxRuns;
    }

    public String prefix() {
        return prefix;
    }

    /** At most this many segments of this tier take part in a structure. */
    public int cap() {
        return cap;
    }

    /** Throughput weight of one body segment. */
    public int weight() {
        return weight;
    }

    /** How many special requirements one special segment of this tier counts for. */
    public int specialValue() {
        return specialValue;
    }

    /** Most runs of a recipe in one cycle when this tier is present. */
    public int maxRuns() {
        return maxRuns;
    }
}
