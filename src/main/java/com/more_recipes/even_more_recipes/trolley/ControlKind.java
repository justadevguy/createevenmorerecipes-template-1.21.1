package com.more_recipes.even_more_recipes.trolley;

/** What a {@link RailControlBlock} does to the trolleys that run through it. */
public enum ControlKind {
    /** Holds a trolley while powered, and keeps trolleys {@value Trolleys#HEADWAY} ticks apart. */
    SIGNAL,
    /** Powered: adds {@value Trolleys#BOOST} blocks per tick to a passing trolley (up to the rail's cap). */
    BOOSTER,
    /** Slows a passing trolley to {@value Trolleys#BRAKE_SPEED} blocks per tick; redstone releases it. */
    BRAKE,
    /** Counts the trolleys and gives a redstone pulse for each. */
    DETECTOR,
    /** Reads how full a passing trolley is: comparator output for {@value Trolleys#FILL_HOLD} ticks, holds nothing. */
    FILL,
    /** Lets two lines join: holds a trolley that came in on the same side as the last one for up to {@value Trolleys#MERGE_WAIT} ticks, so the other side goes first. */
    MERGE,
    /** A filter on the top face: redstone pulse when a passing trolley carries something it accepts; holds nothing. */
    CARGO,
    /** Reads a passing trolley's wear: redstone pulse when it is due for service, comparator = how worn, holds nothing. */
    WEAR,
    /** Reads the line: comparator = trolleys in flight against the limit, goggles and Display Link also give the arrivals per minute. */
    MONITOR,
    /** Reads the fluid in a passing Tanker Trolley: comparator = how full the tank is for {@value Trolleys#FILL_HOLD} ticks, goggles and Display Link show the fluid and mB; plain trolleys are ignored; holds nothing. */
    FLUID,
    /** Reads the line's Dispatch Controller: comparator = unmet requests, goggles and Display Link also give parked trolleys and dispatches per minute; holds nothing. */
    DISPATCH,
    /** Holds trains and trolleys while powered and keeps the next one back for {@value Trolleys#HEADWAY} ticks per car of the last. */
    TRAIN_SIGNAL,
    /** Reads a passing train: redstone pulse, comparator = wagons, goggles and Display Link give address, wagons and items; holds nothing. */
    TRAIN_BOARD
}
