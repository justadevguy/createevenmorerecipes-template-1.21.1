package com.more_recipes.even_more_recipes.redstone.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Redstone Synthesis" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep
 * them as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless.
 */
public final class RedstonePonderTags {

    public static final ResourceLocation REDSTONE_SYNTHESIS = KineticPonder.id("redstone_synthesis");

    private RedstonePonderTags() {}

    /** Every item with a Redstone Synthesis scene: add new ones here as well as in a scene group. */
    public static final String[] REDSTONE_ITEMS = {
        "cinnabar_retort", "compressed_cinnabar_retort", "parallel_cinnabar_retort", "routed_cinnabar_retort",
        "mercury_still", "compressed_mercury_still", "parallel_mercury_still", "routed_mercury_still",
        "amalgamator", "compressed_amalgamator", "parallel_amalgamator", "routed_amalgamator",
        "charge_infuser", "compressed_charge_infuser", "parallel_charge_infuser", "routed_charge_infuser",
        "stabilizing_bath", "compressed_stabilizing_bath", "parallel_stabilizing_bath", "routed_stabilizing_bath",
        "mercury_tilt_switch", "capacitor_bank", "signal_amplifier",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(REDSTONE_SYNTHESIS)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("charged_redstone_lattice")), true, false)
            .title("Redstone Synthesis")
            .description("Machines and gadgets of the long road from red rock to redstone")
            .register();

        var tag = helper.addToTag(REDSTONE_SYNTHESIS);
        for (String item : REDSTONE_ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
