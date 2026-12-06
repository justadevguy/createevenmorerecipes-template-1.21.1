package com.more_recipes.even_more_recipes.foundry.blast_furnace.client;

/**
 * Client side of the Blast Furnace line. The furnace has no moving parts and no custom renderer (the door glow is a
 * blockstate and the smoke comes from the controller's client tick), so there is nothing to register yet.
 */
public final class BlastFurnaceClient {

    private BlastFurnaceClient() {}

    /** From {@code FoundryClient.init}: partial models and sprite shifts must exist before models load. */
    public static void init() {}
}
