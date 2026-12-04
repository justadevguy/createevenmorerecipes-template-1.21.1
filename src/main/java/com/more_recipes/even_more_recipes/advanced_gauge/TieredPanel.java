package com.more_recipes.even_more_recipes.advanced_gauge;

/**
 * Implemented by Create's {@code FactoryPanelBehaviour} (one per gauge panel) through FactoryPanelBehaviourMixin:
 * the tier of the gauge item the panel was placed from. Saved in the panel's NBT as the tier's {@link GaugeTier#nbtKey}.
 */
public interface TieredPanel {

    GaugeTier createevenmorerecipes$getTier();

    void createevenmorerecipes$setTier(GaugeTier tier);
}
