package com.more_recipes.even_more_recipes.industry.exchanger;

import com.simibubi.create.content.processing.recipe.HeatCondition;

/**
 * A machine that works on the heat of the block below it and can say what its current recipe needs (the Crucible and
 * the Autoclave). The Heat Exchanger asks the block above it, because {@code HeatDemand} only knows about Basins:
 * without this a machine that is not a Basin would be heated for free, as the heater never burns fuel for it.
 */
public interface HeatDemander {

    /**
     * The heat the recipe the machine is working on (or waiting to start) needs, ignoring the heat that is there now:
     * {@link HeatCondition#NONE} when it is idle or stalled, or needs a heat that no heater can give (Ultra).
     */
    HeatCondition heatDemand();
}
