package com.more_recipes.even_more_recipes.logext.gauge;

import org.jetbrains.annotations.Nullable;

/** Implemented by Create's {@code FactoryPanelBlockEntity} through {@code FactoryPanelBlockEntityLogExtMixin}: the extensions on it. */
public interface GaugeExtHolder {

    /** The extension state of this gauge block (created on first use). */
    GaugeExt logext$gaugeExt();

    /** The extension state, or null when no extension was ever attached (the hot paths use this: no allocation). */
    @Nullable GaugeExt logext$gaugeExtIfAny();
}
