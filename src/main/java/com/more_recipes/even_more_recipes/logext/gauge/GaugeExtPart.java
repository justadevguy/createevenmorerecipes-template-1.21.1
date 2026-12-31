package com.more_recipes.even_more_recipes.logext.gauge;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;

import net.minecraft.world.item.ItemStack;

/**
 * What {@link GaugeExt} asks of anything attached to a Factory Gauge block: a {@link GaugeExtBlockEntity} plate or the
 * Compressed Hub's stand-in. Every method has a neutral default (no effect).
 */
public interface GaugeExtPart {

    /** True while this part holds the requests of {@code panel} back (Gauge Gate, Gauge Guard, Compressed Hub). */
    default boolean closes(FactoryPanelBehaviour panel) {
        return false;
    }

    /** Ticks between stock checks while the gauge is satisfied (Gauge Eco); 0 = no change. */
    default int ecoTicks() {
        return 0;
    }

    /** Request priority (Gauge Priority); 0 = a plain gauge. */
    default int priority() {
        return 0;
    }

    /** A stock check was skipped by an Eco extension. */
    default void skipped() {}

    /** A panel of the gauge promised {@code count} of {@code stack} (it sent a request or a restock order). */
    default void promised(ItemStack stack, int count) {}
}
