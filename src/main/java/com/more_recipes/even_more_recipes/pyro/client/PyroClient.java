package com.more_recipes.even_more_recipes.pyro.client;

import java.util.LinkedHashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition;
import com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks;
import com.more_recipes.even_more_recipes.pyro.fireworks.StarRollerBlockEntity;
import com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Client side of Pyro: the spinning flywheel of the Fuel Briquette Press, the drums of the two Rollers, the tint of Colourant Salt. */
public final class PyroClient {

    public static final PartialModel FLYWHEEL = SpinningPartRenderer.partial("fuel_briquette_press/flywheel");
    public static final PartialModel STAR_DRUM = SpinningPartRenderer.partial("star_roller/drum");
    public static final PartialModel ROCKET_DRUM = SpinningPartRenderer.partial("rocket_roller/drum");
    public static final PartialModel DYNAMITE_DRUM = SpinningPartRenderer.partial("dynamite_roller/drum");

    private static final Map<String, PartialModel> TWIN_PARTS = new LinkedHashMap<>();

    static {
        for (PyroTwins.Twin twin : PyroTwins.TWINS)
            TWIN_PARTS.put(twin.id(), SpinningPartRenderer.partial(twin.id() + "/" + twin.part()));
    }

    private PyroClient() {}

    /** From {@code FrontierClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PyroClient::registerRenderers);
        modEventBus.addListener(PyroClient::registerVisuals);
        modEventBus.addListener(PyroClient::registerItemColors);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (PyroTwins.Twin twin : PyroTwins.TWINS)
            SpinningPartRenderer.register(event, (BlockEntityType) twin.machine().type().get(), TWIN_PARTS.get(twin.id()));
        SpinningPartRenderer.register(event, Pyro.BRIQUETTE_PRESS.type().get(), FLYWHEEL);
        SpinningPartRenderer.register(event, PyroFireworks.STAR_ROLLER.type().get(), STAR_DRUM);
        SpinningPartRenderer.register(event, PyroFireworks.ROCKET_ROLLER.type().get(), ROCKET_DRUM);
        SpinningPartRenderer.register(event, PyroDemolition.DYNAMITE_ROLLER.type().get(), DYNAMITE_DRUM);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerVisuals(FMLClientSetupEvent event) {
        for (PyroTwins.Twin twin : PyroTwins.TWINS)
            SpinningPartRenderer.visual((BlockEntityType) twin.machine().type().get(), TWIN_PARTS.get(twin.id()));
        SpinningPartRenderer.visual(Pyro.BRIQUETTE_PRESS.type().get(), FLYWHEEL);
        SpinningPartRenderer.visual(PyroFireworks.STAR_ROLLER.type().get(), STAR_DRUM);
        SpinningPartRenderer.visual(PyroFireworks.ROCKET_ROLLER.type().get(), ROCKET_DRUM);
        SpinningPartRenderer.visual(PyroDemolition.DYNAMITE_ROLLER.type().get(), DYNAMITE_DRUM);
    }

    /** Colourant Salt: the dye colour of the stack tints the grains (an undyed salt is pale cream). */
    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? 0xFF000000 | DyedItemColor.getOrDefault(stack, StarRollerBlockEntity.PLAIN_SALT) : 0xFFFFFFFF,
            PyroFireworks.COLOURANT_SALT.get());
    }
}
