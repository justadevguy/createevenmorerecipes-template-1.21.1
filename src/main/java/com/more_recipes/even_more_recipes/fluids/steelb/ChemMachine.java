package com.more_recipes.even_more_recipes.fluids.steelb;

/** A block entity that runs a {@link ChemCore} (Hydrotreater, Steam Cracker, Polymerizer, Prilling Tower). */
public interface ChemMachine extends com.more_recipes.even_more_recipes.maintenance.ChemicalMachine {

    ChemCore core();
}
