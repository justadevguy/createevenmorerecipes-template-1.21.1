package com.more_recipes.even_more_recipes.millworks.steam;

/** What the {@code steam_consumer} Display Source reads from a Steam Hammer or Steam Turbine. */
public interface SteamConsumerInfo {

    /** Steam power this consumer gets, in boiler levels (0 to 18). */
    float steamPower();

    /** Strokes per minute (hammers) or stress capacity in SU (turbines); 0 when idle. */
    int output();

    /** True for a hammer ({@link #output()} is strokes per minute), false for a turbine (SU). */
    boolean isHammer();
}
