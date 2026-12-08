package com.more_recipes.even_more_recipes.smart_pump;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/**
 * What a Smart Mechanical Pump does with its flow: pump freely, never faster than a limit, only a measured batch per
 * redstone pulse, or only while a logistics network is short of an item.
 */
public enum SmartPumpMode implements INamedIconOptions {
    NORMAL(AllIcons.I_ACTIVE, "normal"),
    LIMITED(AllIcons.I_PRIORITY_LOW, "limited"),
    METERED(AllIcons.I_PLAY, "metered"),
    STOCK_DEMAND(AllIcons.I_TARGET, "stock_demand");

    private final AllIcons icon;
    private final String id;

    SmartPumpMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.smart_pump.mode." + id;
    }
}
