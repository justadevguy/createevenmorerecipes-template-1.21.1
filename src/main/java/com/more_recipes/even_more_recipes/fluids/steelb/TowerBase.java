package com.more_recipes.even_more_recipes.fluids.steelb;

/** The base block entity of a segment tower (Prilling Tower, Cooling Tower): its segments tell it when the stack changed. */
public interface TowerBase {

    /** Look at the segments above again on the next tick. */
    void requestScan();

    /** The segments found by the last scan. */
    int segments();
}
