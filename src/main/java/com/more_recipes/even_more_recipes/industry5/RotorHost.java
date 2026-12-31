package com.more_recipes.even_more_recipes.industry5;

/** A turbine block entity that takes a rotor. */
public interface RotorHost {

    RotorSlot rotor();

    /** Called on the server after the rotor was fitted, removed or wore out: the capacity changed. */
    void rotorChanged();

    default boolean takesRotor() {
        return true;
    }
}
