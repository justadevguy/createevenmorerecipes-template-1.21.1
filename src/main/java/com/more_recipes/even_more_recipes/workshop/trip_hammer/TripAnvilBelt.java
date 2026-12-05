package com.more_recipes.even_more_recipes.workshop.trip_hammer;

/**
 * A Trip Anvil built into a belt segment, stored on Create's {@code BeltBlockEntity} (implemented by
 * {@code mixin/TripAnvilBeltBlockEntityMixin}, saved and synced as {@code TripAnvil}). Use {@link TripAnvils} rather
 * than this interface directly.
 */
public interface TripAnvilBelt {

    boolean createevenmorerecipes$hasTripAnvil();

    void createevenmorerecipes$setTripAnvil(boolean anvil);
}
