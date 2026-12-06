package com.more_recipes.even_more_recipes.foundry.heat;

import java.util.Locale;

/**
 * Named temperature ranges, the Foundry's middle heat step between Create's Heated and Superheated. Lang:
 * {@code createevenmorerecipes.temperature.<name>}. A recipe's {@code min_temperature} is a plain number; the band is
 * for goggles, JEI and text.
 */
public enum TemperatureBand {
    COLD(0),
    WARM(Temperature.WARM),
    HOT(Temperature.HOT),
    BLASTING(Temperature.BLASTING),
    WHITE_HOT(Temperature.WHITE_HOT);

    public final int min;

    TemperatureBand(int min) {
        this.min = min;
    }

    public static TemperatureBand of(int temperature) {
        TemperatureBand result = COLD;
        for (TemperatureBand band : values())
            if (temperature >= band.min)
                result = band;
        return result;
    }

    public String langKey() {
        return "createevenmorerecipes.temperature." + name().toLowerCase(Locale.ROOT);
    }
}
