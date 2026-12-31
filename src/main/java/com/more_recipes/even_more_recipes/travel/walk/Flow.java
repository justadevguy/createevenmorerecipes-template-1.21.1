package com.more_recipes.even_more_recipes.travel.walk;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Which way a powered walkway, escalator or lift is running; only picks the animated model. */
public enum Flow implements StringRepresentable {
    STILL, FORWARD, BACK;

    public static final EnumProperty<Flow> PROPERTY = EnumProperty.create("flow", Flow.class);

    public static Flow of(float speed) {
        return speed == 0 ? STILL : speed > 0 ? FORWARD : BACK;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
