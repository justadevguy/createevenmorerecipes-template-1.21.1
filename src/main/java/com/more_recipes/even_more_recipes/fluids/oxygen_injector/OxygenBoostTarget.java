package com.more_recipes.even_more_recipes.fluids.oxygen_injector;

/**
 * Implemented by metallurgical / high-temperature blocks that accept injected Oxygen from an adjacent
 * {@code OxygenInjectorBlockEntity} (Blast Furnace Tuyere, Bessemer Converter, Steel Crucible, Hot Blast Stove).
 * <p>
 * Boosts are timestamped on the receiver and expire automatically after {@code Temperature.AIR_TIMEOUT} ticks so no
 * cleanup hook is needed when a lance stops or is broken.
 */
public interface OxygenBoostTarget {

    /**
     * Called once per tick while an active Oxygen Injector points into this block.
     *
     * @param tempBoost  additive target temperature boost in degrees C (0 if not temperature-based)
     * @param speedBonus additive progress multiplier (e.g. 0.5f = +50% speed)
     */
    void onOxygenBoost(int tempBoost, float speedBonus);

    /** True while this target can actually benefit from Oxygen right now (avoids wasting Oxygen when idle). */
    default boolean needsOxygen() {
        return true;
    }
}
