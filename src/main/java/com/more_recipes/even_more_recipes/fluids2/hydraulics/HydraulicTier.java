package com.more_recipes.even_more_recipes.fluids2.hydraulics;

/** The two metal grades of the Hydraulics machines and lines (Fluid Expansion II X6). */
public enum HydraulicTier {
    CAST_IRON("cast_iron", 24, 85, 64, 128),
    STEEL("steel", 48, 92, 160, 256);

    /** Id fragment (blocks are {@code hydraulic_*} for Cast Iron and {@code steel_hydraulic_*}). */
    public final String id;
    /** Power Unit stress impact in SU per RPM. */
    public final int unitImpact;
    /** Base efficiency of a network built of this grade of line, in percent. */
    public final int baseEfficiency;
    /** Most blocks (lines and machines) a network of this grade of line may have. */
    public final int maxNetwork;
    /** Fastest a Hydraulic Motor of this grade turns. */
    public final int maxMotorRpm;

    HydraulicTier(String id, int unitImpact, int baseEfficiency, int maxNetwork, int maxMotorRpm) {
        this.id = id;
        this.unitImpact = unitImpact;
        this.baseEfficiency = baseEfficiency;
        this.maxNetwork = maxNetwork;
        this.maxMotorRpm = maxMotorRpm;
    }
}
