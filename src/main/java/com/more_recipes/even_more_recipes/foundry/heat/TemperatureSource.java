package com.more_recipes.even_more_recipes.foundry.heat;

/**
 * A block entity with a temperature in degrees C: the Blast Furnace (controller, and its Tuyeres and Tap, which
 * forward to it), the Bessemer Converter and the Hot Blast Stove. The Pyrometer reads it, as goggles do.
 */
public interface TemperatureSource {

    /** The current temperature in degrees C (ambient is {@link Temperature#AMBIENT}). */
    int temperature();

    /** The temperature it is heading for with its current fuel and air, in degrees C. */
    int targetTemperature();

    default TemperatureBand band() {
        return TemperatureBand.of(temperature());
    }
}
