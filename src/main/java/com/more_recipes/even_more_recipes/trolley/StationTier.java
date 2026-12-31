package com.more_recipes.even_more_recipes.trolley;

/** The faster Loading Stations: ticks between two working rounds and stacks moved per round (the plain station: 10 ticks, 1 stack). */
public record StationTier(int interval, int stacks) {

    public static final StationTier BRONZE = new StationTier(8, 2);
    public static final StationTier STEEL = new StationTier(6, 4);
    public static final StationTier TITANIUM = new StationTier(4, 8);
}
