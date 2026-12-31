package com.more_recipes.even_more_recipes.trolley;

import java.util.Locale;

import net.minecraft.world.item.ItemStack;

/**
 * An upgrade a trolley carries: a bit in the {@code trolley_upgrades} data component of its stack ({@link Trolleys#UPGRADES}),
 * added at an anvil ({@link TrolleyUpgradeEvents}) or by an Upgrade Bench. A trolley has at most one upgrade of each
 * {@link Family}; a higher tier replaces the lower one. The bit is the ordinal and is saved: <b>only ever append constants</b>
 * (the first three are the original upgrades, so trolleys saved before the tiers existed read the same).
 */
public enum TrolleyUpgrade {
    /** Adds {@link Trolleys#BEARING_BONUS} to the trolley's speed factor. */
    BEARING(Family.BEARING, 1),
    /** Adds {@link Trolleys#RACK_SLOTS} cargo slots. */
    RACK(Family.RACK, 1),
    /** The trolley is unloaded only at an Addressed Station whose address filter matches its address. */
    LOCK(Family.LOCK, 1),
    /** Steel and Titanium Bearings: 2 and 3 times the Bearing's bonus. */
    BEARING_II(Family.BEARING, 2),
    BEARING_III(Family.BEARING, 3),
    /** Bronze and Titanium Racks: 2 and 3 times the Rack's slots. */
    RACK_II(Family.RACK, 2),
    RACK_III(Family.RACK, 3),
    /** A fixed address ({@link Trolleys#PLATE}), which leaves the trolley's name free. */
    ADDRESS_PLATE(Family.PLATE, 1),
    /** The trolley only loads what a filter accepts ({@link Trolleys#FILTER}). */
    CARGO_FILTER(Family.FILTER, 1),
    /** The trolley drives itself at {@link Trolleys#MOTOR_SPEED} on a line with no (or a slower) Drive Wheel. */
    SELF_DRIVE(Family.MOTOR, 1),
    /** The trolley wears at half the rate ({@link TrolleyCondition}). */
    SEALED_BEARING(Family.SEAL, 1);

    /** What an upgrade changes: a trolley has one upgrade per family. */
    public enum Family {
        BEARING, RACK, LOCK, PLATE, FILTER, MOTOR, SEAL
    }

    private final Family family;
    private final int tier;

    TrolleyUpgrade(Family family, int tier) {
        this.family = family;
        this.tier = tier;
    }

    public Family family() {
        return family;
    }

    public int tier() {
        return tier;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The upgrade of {@code family} in a mask (the highest tier), or null. */
    public static TrolleyUpgrade in(int mask, Family family) {
        TrolleyUpgrade best = null;
        for (TrolleyUpgrade upgrade : VALUES)
            if (upgrade.family == family && (mask & upgrade.bit()) != 0 && (best == null || upgrade.tier > best.tier))
                best = upgrade;
        return best;
    }

    /** The upgrade of {@code family} on a trolley, or null. */
    public static TrolleyUpgrade on(ItemStack trolley, Family family) {
        int mask = trolley.getOrDefault(Trolleys.UPGRADES, 0);
        return mask == 0 ? null : in(mask, family);
    }

    private static final TrolleyUpgrade[] VALUES = values();
}
