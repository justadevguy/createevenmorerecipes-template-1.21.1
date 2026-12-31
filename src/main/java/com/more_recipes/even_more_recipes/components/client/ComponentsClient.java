package com.more_recipes.even_more_recipes.components.client;

import java.util.LinkedHashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.components.Components;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The moving part of each component machine: a rotor spinning with the shaft below (`models/block/components/<id>/rotor`). */
public final class ComponentsClient {

    private static final Map<String, PartialModel> ROTORS = new LinkedHashMap<>();

    static {
        for (String id : Components.MACHINE_IDS) {
            ROTORS.put(id, SpinningPartRenderer.partial("components/" + id + "/rotor"));
            ROTORS.put("compressed_" + id, SpinningPartRenderer.partial("components/compressed_" + id + "/rotor"));
        }
    }

    private ComponentsClient() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ROTORS.forEach((id, rotor) -> SpinningPartRenderer.register(event, Components.MACHINES.get(id).type().get(), rotor));
    }

    public static void registerVisuals() {
        ROTORS.forEach((id, rotor) -> SpinningPartRenderer.visual(Components.MACHINES.get(id).type().get(), rotor));
    }
}
