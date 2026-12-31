package com.more_recipes.even_more_recipes.measuring;

/** A block entity whose face value the panels and the Display Link can copy. */
public interface InstrumentSource {

    InstrumentBlockEntity.Reading reading();
}
