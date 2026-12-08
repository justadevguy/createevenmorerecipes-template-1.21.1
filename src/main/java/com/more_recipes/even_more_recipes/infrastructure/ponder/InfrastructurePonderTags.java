package com.more_recipes.even_more_recipes.infrastructure.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Infrastructure" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless. Scene
 * groups add their item ids to {@link #ITEMS} under their own comment.
 */
public final class InfrastructurePonderTags {

    public static final ResourceLocation INFRASTRUCTURE = KineticPonder.id("infrastructure");

    private InfrastructurePonderTags() {}

    /** Every item with an Infrastructure scene: add new ones here as well as in {@link InfrastructurePonderScenes}. */
    public static final String[] ITEMS = {
        // P1 Fluid instruments, Faucet
        "pressure_gauge", "flow_meter", "relief_valve", "fluid_manifold", "faucet",

        // P2 Water, fire safety, Steam Vent, Incinerator, E-Stop
        "sprinkler", "steel_sprinkler", "smoke_detector", "fire_hydrant", "factory_siren", "steam_vent", "incinerator", "emergency_stop",

        // P3 Smokestacks, Blast Door, Silo, Drum, Weighbridge
        "smokestack", "compressed_smokestack", "blast_door", "steel_silo", "steel_drum", "weighbridge",

    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(INFRASTRUCTURE)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("fire_hydrant")), true, false)
            .title("Infrastructure")
            .description("Gauges, sprinklers, hydrants, alarms, blast doors, silos and smokestacks that keep a factory running")
            .register();

        var tag = helper.addToTag(INFRASTRUCTURE);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
        // Smart Mechanical Pump scenes (all 14 tiers)
        for (var pump : com.more_recipes.even_more_recipes.smart_pump.SmartPumps.ALL)
            tag.add(pump.item().getId());
    }
}
