package com.more_recipes.even_more_recipes.fluids.mechanics;

/**
 * A block entity in a pipe network that warms viscous fluids (the Pipe Heater). The viscosity hook on Create's
 * {@code FluidNetwork.tick} counts these among the network's visited positions: each one that
 * {@link #isHeatingPipes()} covers {@link #HEATED_LENGTH} blocks of path, and a fully covered network flows at the
 * normal speed. See {@code guide/systems/fluid-expansion.md}, "Viscosity".
 */
public interface HeatedPipe {

    /** Blocks of pipe path one heater covers. */
    int HEATED_LENGTH = 32;

    /** True while the heater is lit (fuelled). */
    boolean isHeatingPipes();
}
