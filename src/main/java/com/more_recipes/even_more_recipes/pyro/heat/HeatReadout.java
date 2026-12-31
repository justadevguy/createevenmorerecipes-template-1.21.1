package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.List;

import net.minecraft.network.chat.MutableComponent;

/** A Pyro heater that the Burner Gauge's Display Source can say more about than its heat (fuel or charge left). */
public interface HeatReadout {

    /** Extra lines after the heat line, short enough for a Display Board. */
    List<MutableComponent> heatReadout();
}
