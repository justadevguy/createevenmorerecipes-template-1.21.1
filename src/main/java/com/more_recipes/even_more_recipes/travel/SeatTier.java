package com.more_recipes.even_more_recipes.travel;

/** The rider seats and their top speed in blocks per tick; the route's slowest Overhead Rail caps it as well. */
public final class SeatTier {
    public static final SeatTier TROLLEY = new SeatTier("trolley_seat", 1.0f, 1);
    public static final SeatTier EXPRESS = new SeatTier("express_seat", 2.0f, 1);
    public static final SeatTier TITANIUM = new SeatTier("titanium_seat", 4.0f, 1);
    public static final SeatTier TANDEM = new SeatTier("tandem_seat", 1.5f, 2);

    public final String id;
    public final float speed;

    /** Riders it carries. */
    public final int riders;

    public SeatTier(String id, float speed, int riders) {
        this.id = id;
        this.speed = speed;
        this.riders = riders;
    }
}
