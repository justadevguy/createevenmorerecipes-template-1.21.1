package com.more_recipes.even_more_recipes.hardware.upgrade;

import net.minecraft.world.item.Item;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/**
 * A Machine Upgrade: fitted by right-clicking a Workshop-base machine (see {@link MachineUpgradeState}). The numbers
 * are copied into the lang text and the JEI info pages by hand.
 */
public class MachineUpgradeItem extends Item {

    /**
     * Machines hold at most one upgrade of each kind (one upgrade, or two on a Compressed machine). CRYSTAL (Tuning
     * Crystals) has its own slots on top of those: 1, or 2 on a Compressed machine, never two of the same crystal.
     */
    public enum Kind { BEARING, GEARSET, LOADER, FLYWHEEL, SEAL, CRYSTAL, SERVO, GOVERNOR, LENS, MOTOR, OILER, MENDER, SPECIAL }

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
    private final float minRpmFactor;
    private final float speedCap;
    private float yieldFactor = 1;
    private Set<String> machines = Set.of();

    public MachineUpgradeItem(Properties properties, Kind kind, float speedFactor, float stressFactor, int pushPerPulse,
                              boolean pulls) {
        this(properties, kind, speedFactor, stressFactor, pushPerPulse, pulls, 1, 0);
    }

    /**
     * {@code minRpmFactor} scales the machine's minimum RPM (Servo Kits: 0.5, 0.25); {@code speedCap} (RPM, 0 = none) caps the
     * speed progress is made at (Governor Kits: 64, 128).
     */
    public MachineUpgradeItem(Properties properties, Kind kind, float speedFactor, float stressFactor, int pushPerPulse,
                              boolean pulls, float minRpmFactor, float speedCap) {
        super(properties);
        this.minRpmFactor = minRpmFactor;
        this.speedCap = speedCap;
        this.kind = kind;
        this.speedFactor = speedFactor;
        this.stressFactor = stressFactor;
        this.pushPerPulse = pushPerPulse;
        this.pulls = pulls;
    }

    /** Fits only these machines of ours, by the id of the plain one (their Compressed versions too). None: every machine. */
    public MachineUpgradeItem only(String... machines) {
        this.machines = Set.of(machines);
        return this;
    }

    /** Multiplies the chance of by-products, never on a recipe that gives metal. */
    public MachineUpgradeItem yields(float factor) {
        yieldFactor = factor;
        return this;
    }

    public float yieldFactor() {
        return yieldFactor;
    }

    /** The ids given to {@link #only}. */
    public Set<String> machines() {
        return machines;
    }

    public boolean fits(Block block) {
        return machines.isEmpty() || machines.contains(BuiltInRegistries.BLOCK.getKey(block).getPath().replaceFirst("^(super)?compressed_", ""));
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

    /** Multiplier on the machine's minimum RPM (1 = unchanged). */
    public float minRpmFactor() {
        return minRpmFactor;
    }

    /** Speed in RPM progress is capped at (0 = no cap). */
    public float speedCap() {
        return speedCap;
    }
}
