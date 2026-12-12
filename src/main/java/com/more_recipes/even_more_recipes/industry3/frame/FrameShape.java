package com.more_recipes.even_more_recipes.industry3.frame;

/** How a framework multiblock grows from its controller. */
public enum FrameShape {
    /** Segments stack upward on the controller. */
    TOWER,
    /** Segments extend in a line behind the controller (opposite its facing). */
    LINE,
    /** Segments spread over a flat layer (the controller's Y level) in every horizontal direction. */
    HALL
}
