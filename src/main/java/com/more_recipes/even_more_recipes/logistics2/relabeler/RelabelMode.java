package com.more_recipes.even_more_recipes.logistics2.relabeler;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** How the Address Relabeler writes the new address. */
public enum RelabelMode implements INamedIconOptions {
    /** The "to" address replaces the old one ("*" in it is filled from the "*" of the "from" pattern). */
    REPLACE(AllIcons.I_REPLACE, "replace"),
    /** The "to" address goes in front of the old one. */
    PREFIX(AllIcons.I_MTD_LEFT, "prefix"),
    /** The "to" address goes behind the old one. */
    SUFFIX(AllIcons.I_MTD_RIGHT, "suffix");

    private final AllIcons icon;
    private final String id;

    RelabelMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.address_relabeler.mode." + id;
    }
}
