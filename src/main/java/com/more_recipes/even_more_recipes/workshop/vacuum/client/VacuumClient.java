package com.more_recipes.even_more_recipes.workshop.vacuum.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Item Vacuums' fan: a partial spinning with the shaft below. */
public final class VacuumClient {

    public static final PartialModel ANDESITE_FAN = SpinningPartRenderer.partial("andesite_item_vacuum/fan");
    public static final PartialModel BRASS_FAN = SpinningPartRenderer.partial("brass_item_vacuum/fan");

    private VacuumClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, ItemVacuums.ANDESITE.type().get(), ANDESITE_FAN);
        SpinningPartRenderer.register(event, ItemVacuums.BRASS.type().get(), BRASS_FAN);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(ItemVacuums.ANDESITE.type().get(), ANDESITE_FAN);
        SpinningPartRenderer.visual(ItemVacuums.BRASS.type().get(), BRASS_FAN);
    }
}
