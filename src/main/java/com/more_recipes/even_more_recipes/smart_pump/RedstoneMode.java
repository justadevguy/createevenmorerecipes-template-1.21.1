package com.more_recipes.even_more_recipes.smart_pump;

/** How a Smart Mechanical Pump reacts to redstone (Normal and Limited mode, and Stock Demand). */
public enum RedstoneMode {
    IGNORE("ignore"),
    STOP_WHEN_POWERED("stop_when_powered"),
    RUN_WHEN_POWERED("run_when_powered");

    public final String id;

    RedstoneMode(String id) {
        this.id = id;
    }

    public String langKey() {
        return "createevenmorerecipes.smart_pump.redstone." + id;
    }

    public RedstoneMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** Whether a pump with this setting may run given its redstone state. */
    public boolean allows(boolean powered) {
        return switch (this) {
            case IGNORE -> true;
            case STOP_WHEN_POWERED -> !powered;
            case RUN_WHEN_POWERED -> powered;
        };
    }

    public static RedstoneMode byOrdinal(int ordinal) {
        RedstoneMode[] values = values();
        return values[Math.floorMod(ordinal, values.length)];
    }
}
