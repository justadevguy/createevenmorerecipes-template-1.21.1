package com.more_recipes.even_more_recipes.fitting;

/** A block entity that takes table fittings (tools/tables/fittings_table.py); see {@link Fittings}. */
public interface Fittable {

    /** The parts fitted to this machine, or null if this block takes none. */
    FittingState fittings();
}
