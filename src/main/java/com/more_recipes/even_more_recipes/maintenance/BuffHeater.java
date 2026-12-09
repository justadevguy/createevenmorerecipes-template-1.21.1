package com.more_recipes.even_more_recipes.maintenance;

/**
 * A heater block entity that takes Fuel Economy (Create's Blaze Burners are covered without it). Its fuel countdown
 * calls {@link MachineBuffs#burnStep} (one tick of fuel) or {@link MachineBuffs#burnScale} (an amount).
 */
public interface BuffHeater {
}
