package com.more_recipes.even_more_recipes.fluids.cold;

/**
 * A machine whose current recipe needs cold (the Distillation Column and the Cryo Chiller). A Cold Plate next to it
 * drains its fluid only while a neighbour demands cold that the plate's fluid gives, like the Heat Exchanger's
 * {@code HeatDemander}.
 */
public interface ColdDemander {

    /**
     * The cold the recipe the machine is working on (or waiting to start) needs, ignoring the cold that is there
     * now: {@link ColdLevel#NONE} when it is idle, stalled or its recipe needs no cold.
     */
    ColdLevel coldDemand();
}
