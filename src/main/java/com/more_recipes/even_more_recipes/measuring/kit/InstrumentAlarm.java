package com.more_recipes.even_more_recipes.measuring.kit;

/** Lamp and redstone of a generated instrument: from `at` of 15 on, or up to it. at = 0: never. */
public record InstrumentAlarm(int at, boolean below) {

    public static final InstrumentAlarm NONE = new InstrumentAlarm(0, false);

    public boolean test(int value) {
        return at > 0 && (below ? value <= at : value >= at);
    }
}
