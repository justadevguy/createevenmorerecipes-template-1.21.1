package com.more_recipes.even_more_recipes.pyro.heat;

/**
 * The three Pyro burners (one block class, one block entity type). Numbers are quoted in lang, JEI and the guide
 * ({@code tools/pyro/gen_pyro_chat6.py}): change them together.
 * <ul>
 * <li>Pellet Burner (Fire): any item that burns, its furnace time in Kindled ticks; Fuel Pellets count double. Kindled only.</li>
 * <li>Gas Burner (Combustion): the Gas Turbine's fuel gases by pipe, {@value #GAS_FACTOR}x the turbine's ticks per mB. Kindled only.</li>
 * <li>Oil Burner (Combustion): the Combustion Engine's liquid fuels except lava, burn per mB / {@value #OIL_DIVISOR}; Kindled, or
 * Seething for a Superheated recipe at {@value #SEETHING_RATE}x the fuel.</li>
 * </ul>
 */
public enum BurnerKind {
    PELLET("pellet_burner", 0, false),
    GAS("gas_burner", 2000, false),
    OIL("oil_burner", 4000, true);

    /** Item slot size of the Pellet Burner. */
    public static final int SLOT_LIMIT = 64;
    /** Fuel Pellets burn this many times their furnace time in a Pellet Burner. */
    public static final int PELLET_FACTOR = 2;
    /** Gas: Kindled ticks per mB = the Gas Turbine's ticks per mB times this. */
    public static final int GAS_FACTOR = 2;
    /** Oil: Kindled ticks per mB = the fuel's burn per mB divided by this (the Pyro engines' divisor). */
    public static final int OIL_DIVISOR = 4;
    /** mB drained per fuel unit. */
    public static final int FLUID_UNIT = 10;
    /** Kindled ticks spent per tick while Seething (Oil Burner only). */
    public static final int SEETHING_RATE = 4;
    /** Oil Burner soot per 1000 burn ticks (no ash: oil leaves none). */
    public static final float OIL_SOOT = 0.10f;

    private final String id;
    private final int tankSize;
    private final boolean seething;

    BurnerKind(String id, int tankSize, boolean seething) {
        this.id = id;
        this.tankSize = tankSize;
        this.seething = seething;
    }

    public String id() { return id; }
    public int tankSize() { return tankSize; }
    public boolean hasTank() { return tankSize > 0; }
    public boolean itemFuel() { return this == PELLET; }
    /** Whether it can go Seething (Superheated). Never Ultra. */
    public boolean canSeethe() { return seething; }
}
