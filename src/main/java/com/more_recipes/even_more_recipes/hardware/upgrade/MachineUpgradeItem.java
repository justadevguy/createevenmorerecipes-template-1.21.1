package com.more_recipes.even_more_recipes.hardware.upgrade;

import net.minecraft.world.item.Item;

/**
 * A Machine Upgrade: fitted by right-clicking a Workshop-base machine (see {@link MachineUpgradeState}). The numbers
 * are copied into the lang text and the JEI info pages by hand.
 */
public class MachineUpgradeItem extends Item {

    /**
     * Machines hold at most one upgrade of each kind (one upgrade, or two on a Compressed machine). CRYSTAL (Tuning
     * Crystals) has its own slots on top of those: 1, or 2 on a Compressed machine, never two of the same crystal.
     */
    public enum Kind { BEARING, GEARSET, LOADER, FLYWHEEL, CRYSTAL }

    /** Flywheel: ticks the machine keeps working at its last speed once the shaft stops (5 s). */
    public static final int FLYWHEEL_COAST_TICKS = 100;
    /** Flywheel: ticks of continuous running that refill the stored momentum (10 s). */
    public static final int FLYWHEEL_RECHARGE_TICKS = 200;

    /** Items a Loader moves per 8 ticks (pushed out; the pulling Loader pulls {@link #PULL_PER_PULSE}). */
    public static final int PULSE_TICKS = 8;
    public static final int PULL_PER_PULSE = 16;

    private final Kind kind;
    private final float speedFactor;
    private final float stressFactor;
    private final int pushPerPulse;
    private final boolean pulls;

    public MachineUpgradeItem(Properties properties, Kind kind, float speedFactor, float stressFactor, int pushPerPulse,
                              boolean pulls) {
        super(properties);
        this.kind = kind;
        this.speedFactor = speedFactor;
        this.stressFactor = stressFactor;
        this.pushPerPulse = pushPerPulse;
        this.pulls = pulls;
    }

    public Kind kind() {
        return kind;
    }

    /** Progress multiplier, on top of the machine's own speed multiplier. */
    public float speedFactor() {
        return speedFactor;
    }

    /** Stress multiplier. */
    public float stressFactor() {
        return stressFactor;
    }

    /** Items pushed from the output slots per pulse (Loaders only). */
    public int pushPerPulse() {
        return pushPerPulse;
    }

    /** Whether it also pulls inputs from the opposite face (the Advanced Spring Loader). */
    public boolean pulls() {
        return pulls;
    }
}
