package com.more_recipes.even_more_recipes.indlog.andon;

import net.minecraft.util.StringRepresentable;

/** The lamp an Andon Tower shows. */
public enum AndonLight implements StringRepresentable {
    /** No port next to it. */
    OFF("off"),
    /** Running: ingredients stocked or on the way. */
    GREEN("green"),
    /** Starved: the port is waiting for stock. */
    AMBER("amber"),
    /** Blocked or broken: output stuck, or no machine, recipe, product or Frogport. */
    RED("red");

    private final String key;

    AndonLight(String key) {
        this.key = key;
    }

    @Override
    public String getSerializedName() {
        return key;
    }
}
