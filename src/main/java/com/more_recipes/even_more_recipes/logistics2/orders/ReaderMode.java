package com.more_recipes.even_more_recipes.logistics2.orders;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** What an Order Reader does with an order the network cannot fill completely. */
public enum ReaderMode implements INamedIconOptions {
    /** Sends nothing unless every item is in stock. */
    ALL_OR_NOTHING(AllIcons.I_FULL_REQUESTS, "all"),
    /** Sends whatever is in stock. */
    PARTIAL(AllIcons.I_PARTIAL_REQUESTS, "partial");

    private final AllIcons icon;
    private final String id;

    ReaderMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.order_reader.mode." + id;
    }
}
