package com.more_recipes.even_more_recipes.advanced_gauge;

/**
 * Implemented by Create's {@code FactoryPanelBehaviour} (one per gauge panel) through FactoryPanelBehaviourMixin:
 * whether the panel was placed from an Advanced Factory Gauge. Saved in the panel's NBT as {@code Advanced}.
 */
public interface AdvancedPanel {

    boolean createevenmorerecipes$isAdvanced();

    void createevenmorerecipes$setAdvanced(boolean advanced);
}
