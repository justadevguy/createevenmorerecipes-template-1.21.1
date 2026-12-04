package com.more_recipes.even_more_recipes.network.port;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Every loaded Production Port on the server, so a network's ports (and what each makes) can be listed:
 * the Network Monitor reads it, and a future Dispatch Core can pick a port to drive.
 */
public final class ProductionPorts {

    private static final Set<ProductionPortBlockEntity> LOADED = Collections.newSetFromMap(new WeakHashMap<>());

    static synchronized void add(ProductionPortBlockEntity port) {
        LOADED.add(port);
    }

    static synchronized void remove(ProductionPortBlockEntity port) {
        LOADED.remove(port);
    }

    /** The loaded ports tuned to {@code network}. */
    public static synchronized List<ProductionPortBlockEntity> on(UUID network) {
        List<ProductionPortBlockEntity> ports = new ArrayList<>();
        for (ProductionPortBlockEntity port : LOADED)
            if (!port.isRemoved() && network.equals(port.network()))
                ports.add(port);
        return ports;
    }

    private ProductionPorts() {}
}
