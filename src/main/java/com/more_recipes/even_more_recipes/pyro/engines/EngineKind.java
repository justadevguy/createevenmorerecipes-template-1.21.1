package com.more_recipes.even_more_recipes.pyro.engines;

/**
 * The five Pyro engines (one block class, one block entity type). Numbers are quoted in lang, JEI and the guide
 * ({@code tools/pyro/gen_pyro_chat5.py}): change them together.
 * <ul>
 * <li>Stirling Engine: no fuel, runs on the heat of the block below (Kindled 16 RPM, Seething 32 RPM).</li>
 * <li>Two-Stroke Engine: items, a unit lasts a third of the furnace time, leaves ash and soot for an Ash Pan.</li>
 * <li>Gas Engine: the fuel gases of the Gas Turbine, pipe-fed.</li>
 * <li>Rotary Engine: the liquid fuels of the Combustion Engine, high RPM, low torque, twice as thirsty.</li>
 * <li>Cogeneration Unit: both kinds of fuel, little stress, and Kindled heat for a Basin or boiler on top.</li>
 * </ul>
 */
public enum EngineKind {
    STIRLING("stirling_engine", 16, 48, 0, false),
    TWO_STROKE("two_stroke_engine", 24, 64, 0, true),
    GAS("gas_engine", 32, 96, 2000, false),
    ROTARY("rotary_engine", 128, 24, 4000, false),
    COGENERATION("cogeneration_unit", 16, 64, 2000, false);

    /** Items burn for their furnace time divided by this (Two-Stroke). */
    public static final int ITEM_DIVISOR = 3;
    /** Liquid fuels burn for burn-per-mB divided by this (the Combustion Engine's quarter), Rotary and Cogeneration. */
    public static final int FLUID_DIVISOR = 4;
    /** The Rotary Engine burns its liquid twice as fast. */
    public static final int ROTARY_THIRST = 2;
    /** mB of fluid a unit burns. */
    public static final int FLUID_UNIT = 50;
    public static final int SLOT_LIMIT = 16;
    /** Stirling: RPM multiplier on a Seething heater. */
    public static final int SEETHING_FACTOR = 2;

    private final String id;
    private final int rpm;
    private final int capacity;
    private final int tankSize;
    private final boolean itemFuel;

    EngineKind(String id, int rpm, int capacity, int tankSize, boolean itemFuel) {
        this.id = id;
        this.rpm = rpm;
        this.capacity = capacity;
        this.tankSize = tankSize;
        this.itemFuel = itemFuel;
    }

    public String id() { return id; }
    /** The RPM of normal fuel (blaze fuel in the Rotary Engine doubles it). */
    public int rpm() { return rpm; }
    /** Stress capacity per RPM. */
    public int capacity() { return capacity; }
    public int tankSize() { return tankSize; }
    public boolean hasTank() { return tankSize > 0; }
    public boolean itemFuel() { return itemFuel; }
    public boolean burnsFuel() { return this != STIRLING; }
}
