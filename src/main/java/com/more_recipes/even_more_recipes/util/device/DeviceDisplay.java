package com.more_recipes.even_more_recipes.util.device;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.behaviour.display.DisplaySource;

/** The Display Link source every device shares. */
public final class DeviceDisplay {
    public static final Supplier<DisplaySource> SOURCE = DisplayKit.source("device", Device.class,
        DisplayKit.mode("status", device -> device.parts().statusLines()),
        DisplayKit.mode("contents", device -> device.parts().contentLines()));

    private DeviceDisplay() {}
}
