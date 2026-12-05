package com.more_recipes.even_more_recipes.kinetic.lubricator;

import com.simibubi.create.content.kinetics.KineticNetwork;

/**
 * Added to Create's {@code KineticNetwork} by {@code KineticNetworkLubricationMixin}: the game time until which the
 * network counts as lubricated. While it is, every member with a positive stress counts for
 * {@link #STRESS_FACTOR} of it (accumulators excluded, see the mixin). Lubricators push the time forward each time
 * they use oil; several on one network don't stack.
 */
public interface LubricatedNetwork {

    float STRESS_FACTOR = 0.75f;

    long createevenmorerecipes$getLubricatedUntil();

    void createevenmorerecipes$setLubricatedUntil(long gameTime);

    static LubricatedNetwork of(KineticNetwork network) {
        return (LubricatedNetwork) network;
    }

    default boolean createevenmorerecipes$isLubricated(long gameTime) {
        return gameTime <= createevenmorerecipes$getLubricatedUntil();
    }
}
