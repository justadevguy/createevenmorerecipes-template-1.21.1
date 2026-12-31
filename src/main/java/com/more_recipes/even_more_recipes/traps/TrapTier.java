package com.more_recipes.even_more_recipes.traps;

import net.minecraft.world.level.material.MapColor;

/**
 * The 8 main progression metal tiers used by the Traps & Fortifications update.
 */
public enum TrapTier {
    IRON("iron", 1.0f, MapColor.METAL, 4.0f, 3.0f, 6.0f, 1.5f, 40, false, false, 6.0f),
    GALVANIZED_IRON("galvanized_iron", 1.5f, MapColor.COLOR_LIGHT_GRAY, 5.5f, 3.5f, 8.0f, 2.0f, 50, false, false, 8.0f),
    BRONZE("bronze", 2.0f, MapColor.COLOR_ORANGE, 7.0f, 4.0f, 10.0f, 2.5f, 60, false, false, 10.0f),
    CAST_IRON("cast_iron", 3.0f, MapColor.COLOR_GRAY, 9.0f, 4.5f, 13.0f, 3.0f, 80, false, false, 18.0f),
    STEEL("steel", 4.0f, MapColor.STONE, 11.0f, 5.0f, 16.0f, 4.0f, 90, false, true, 24.0f),
    TITANIUM("titanium", 6.0f, MapColor.SNOW, 13.5f, 5.5f, 20.0f, 5.0f, 100, false, true, 40.0f),
    BLAZESTEEL("blazesteel", 8.0f, MapColor.NETHER, 16.0f, 6.5f, 26.0f, 6.5f, 120, true, true, 60.0f),
    // Chat 3 of the Cryosteel update: grade 9, no fire but frostbite (see TrapDamageHelper), player-kill credit like Blazesteel.
    CRYOSTEEL("cryosteel", 9.0f, MapColor.ICE, 19.0f, 7.0f, 31.0f, 7.5f, 140, false, true, 80.0f);

    public final String id;
    public final float grade;
    public final MapColor mapColor;
    public final float spikeDamage;
    public final float mineRadius;
    public final float mineDamage;
    public final float wireDamage;
    public final int bearTrapRootTicks;
    public final boolean fireproof;
    public final boolean armorPiercing;
    public final float blastResistance;

    TrapTier(String id, float grade, MapColor mapColor, float spikeDamage, float mineRadius,
             float mineDamage, float wireDamage, int bearTrapRootTicks, boolean fireproof,
             boolean armorPiercing, float blastResistance) {
        this.id = id;
        this.grade = grade;
        this.mapColor = mapColor;
        this.spikeDamage = spikeDamage;
        this.mineRadius = mineRadius;
        this.mineDamage = mineDamage;
        this.wireDamage = wireDamage;
        this.bearTrapRootTicks = bearTrapRootTicks;
        this.fireproof = fireproof;
        this.armorPiercing = armorPiercing;
        this.blastResistance = blastResistance;
    }

    public boolean isThermalGated() {
        return this.grade >= BRONZE.grade;
    }

    public boolean isPlayerKillByDefault() {
        return this == BLAZESTEEL || this == CRYOSTEEL;
    }

    /** Cryosteel traps freeze what they hit (slowness and powder-snow frostbite) instead of igniting it. */
    public boolean isFreezing() {
        return this == CRYOSTEEL;
    }
}
