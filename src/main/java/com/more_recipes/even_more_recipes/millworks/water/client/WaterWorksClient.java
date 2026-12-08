package com.more_recipes.even_more_recipes.millworks.water.client;

/**
 * Client side of M5a Water. Everything is a static blockstate model (the pumps' moving parts are not animated), so there
 * is nothing to register yet; the hook stays so a later change (a Flywheel visual for the pumps) has a place.
 */
public final class WaterWorksClient {

    private WaterWorksClient() {}

    /** From {@code MillworksClient.init}. */
    public static void init() {}
}
