package com.more_recipes.even_more_recipes.foundry.heat;

/**
 * How hot the air from a Hot Blast Stove is. WARM comes from Coke or Coke Oven Gas, HOT only from Fuel Gas (which
 * needs the Distillation Column, so Steel). Only a HOT blast can push a Coke Firebox to Superheated; any grade raises
 * a Blast Furnace's or Bessemer Converter's temperature.
 */
public enum BlastGrade {
    WARM,
    HOT;

    public boolean atLeast(BlastGrade other) {
        return ordinal() >= other.ordinal();
    }
}
