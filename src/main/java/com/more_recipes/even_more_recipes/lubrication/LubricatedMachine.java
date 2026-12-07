package com.more_recipes.even_more_recipes.lubrication;

/**
 * Marker for this mod's kinetic block entities whose working speed reads {@link Lubrications#speedFactor}. Oilers, Oil
 * Cans, grease and the Central Lubricator only lubricate a block entity that {@link Lubrications#isMachine} accepts:
 * Create's processing machines (by class) or one that implements this.
 */
public interface LubricatedMachine {}
