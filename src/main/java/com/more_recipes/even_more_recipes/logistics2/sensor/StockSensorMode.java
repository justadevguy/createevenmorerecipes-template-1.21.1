package com.more_recipes.even_more_recipes.logistics2.sensor;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

/** What a Stock Sensor's redstone signal says about its item's stock against the threshold. */
public enum StockSensorMode implements INamedIconOptions {
    /** 0 when there is none, 15 at the threshold, in proportion between. */
    FILL(AllIcons.I_PRIORITY_VERY_LOW, "fill"),
    /** 15 while the stock is below the threshold, else 0. */
    LOW(AllIcons.I_PRIORITY_HIGH, "low"),
    /** 15 while the stock has reached the threshold, else 0. */
    HIGH(AllIcons.I_ACTIVE, "high");

    private final AllIcons icon;
    private final String id;

    StockSensorMode(AllIcons icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return "createevenmorerecipes.stock_sensor.mode." + id;
    }

    /** The signal (0-15) for this mode. */
    public int signal(int stock, int threshold) {
        return switch (this) {
            case FILL -> stock >= threshold ? 15 : stock <= 0 ? 0 : Math.max(1, (int) (15L * stock / threshold));
            case LOW -> stock < threshold ? 15 : 0;
            case HIGH -> stock >= threshold ? 15 : 0;
        };
    }
}
