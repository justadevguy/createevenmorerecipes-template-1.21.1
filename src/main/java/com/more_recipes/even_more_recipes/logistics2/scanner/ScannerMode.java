package com.more_recipes.even_more_recipes.logistics2.scanner;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** What a Package Scanner's redstone output says about the packages that pass. */
public enum ScannerMode implements INamedIconOptions {
    /** A 4-tick pulse of 15 for every matching package. */
    PULSE(AllIcons.I_ACTIVE, "pulse"),
    /** Holds a strength for the last matching package: 1 to 15 by how many of its 9 slots are filled. */
    CONTENTS(AllIcons.I_FILL, "contents");

    private final AllIcons icon;
    private final String id;

    ScannerMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.package_scanner.mode." + id;
    }
}
