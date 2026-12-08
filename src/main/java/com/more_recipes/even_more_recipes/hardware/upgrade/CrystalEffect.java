package com.more_recipes.even_more_recipes.hardware.upgrade;

/**
 * What a Tuning Crystal does to the machine it is fitted to (the effects are implemented per machine in the Quartz
 * update's stage Q3; this is only the list and the Prismatic rule).
 */
public enum CrystalEffect {
    /** A redstone signal pauses the machine; a comparator reads its progress. */
    SIGNAL,
    /** Keeps the last heat level for a while after the heater drops. */
    HEAT_HOLD,
    /** Lubricant on the machine lasts longer. */
    COOLANT,
    /** Outputs go to a paired Ender Receptacle. */
    ENDER,
    /** Better chances on chanced outputs of recipes with no metal output. */
    VERDANT,
    /** No sound, no particles. */
    SILENT,
    /** Signal + Heat-Hold + Coolant + Silent. */
    PRISMATIC;

    /** Whether a crystal with this effect also gives {@code other} (itself, or Prismatic's four). */
    public boolean provides(CrystalEffect other) {
        if (this == other)
            return true;
        return this == PRISMATIC && (other == SIGNAL || other == HEAT_HOLD || other == COOLANT || other == SILENT);
    }
}
