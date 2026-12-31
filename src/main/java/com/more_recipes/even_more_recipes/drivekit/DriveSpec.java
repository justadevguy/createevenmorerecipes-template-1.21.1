package com.more_recipes.even_more_recipes.drivekit;

/** What a drive of drives_table.py does. {@code values}: the ratios or speed limits on its value box. */
public record DriveSpec(Mode mode, float[] values, String rule, int limit) {

    public enum Mode { RATIO, GOVERNOR, CLUTCH }
}
