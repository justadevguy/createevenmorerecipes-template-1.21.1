package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** What a Tank Level Gauge's redstone signal says. */
public enum TankGaugeMode implements INamedIconOptions {
    /** 0 when empty, 15 when full, in proportion between (at least 1 with any fluid). */
    LEVEL(AllIcons.I_PRIORITY_VERY_LOW, "level"),
    /** 15 while the tank is below the threshold. */
    LOW(AllIcons.I_PRIORITY_HIGH, "low"),
    /** 15 once the tank has reached the threshold. */
    HIGH(AllIcons.I_ACTIVE, "high");

    private final AllIcons icon;
    private final String id;

    TankGaugeMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.tank_level_gauge.mode." + id;
    }

    /** The signal (0-15) for a tank holding {@code amount} of {@code capacity}, against a threshold in percent. */
    public int signal(long amount, long capacity, int thresholdPercent) {
        if (capacity <= 0)
            return 0;
        boolean low = amount * 100 < (long) thresholdPercent * capacity;
        return switch (this) {
            case LEVEL -> amount <= 0 ? 0 : (int) Math.max(1, 15 * amount / capacity);
            case LOW -> low ? 15 : 0;
            case HIGH -> low ? 0 : 15;
        };
    }
}
