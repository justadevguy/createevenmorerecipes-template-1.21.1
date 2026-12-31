package com.more_recipes.even_more_recipes.logext.hub;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** When the Compressed Hub shuts the hosts it serves. */
public enum HubMode implements INamedIconOptions {
    /** Shut while the Hub has a redstone signal. */
    SHUT_ON_SIGNAL(AllIcons.I_PRIORITY_HIGH, "shut_on_signal"),
    /** Shut while the Hub has no redstone signal (a signal opens everything). */
    SHUT_WITHOUT_SIGNAL(AllIcons.I_CONFIRM, "shut_without_signal");

    private final AllIcons icon;
    private final String id;

    HubMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.logext.hub.mode." + id;
    }
}
