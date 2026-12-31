package com.more_recipes.even_more_recipes.logext.gauge;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** What a Gauge Output signals (15 while true, else 0), over the active panels of the gauge that have an item set. */
public enum GaugeOutputMode implements INamedIconOptions {
    /** Every panel has its target in stock. */
    SATISFIED(AllIcons.I_CONFIRM, "satisfied"),
    /** A panel is short and nothing promised covers it. */
    SHORT(AllIcons.I_PRIORITY_HIGH, "short"),
    /** A panel is short but what it requested covers it (a delivery is on its way). */
    REQUESTING(AllIcons.I_PLAY, "requesting");

    private final AllIcons icon;
    private final String id;

    GaugeOutputMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.logext.output.mode." + id;
    }
}
