package com.more_recipes.even_more_recipes.deepfreeze.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** The "Deep Freeze" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain literals). */
public final class DeepFreezePonderTags {

    public static final ResourceLocation DEEP_FREEZE = KineticPonder.id("deep_freeze");

    private DeepFreezePonderTags() {}

    /** The items listed under the tag: each has a scene. */
    private static final String[] ITEMS = {
        "chilled_mechanism", "frozen_mechanism", "ice_mechanism", "cold_manifold", "compressed_cold_plate", "frost_sensor",
        "ice_chest", "flash_freezer", "cryo_crystallizer", "vacuum_deposition_chamber", "cryo_grenade",
        "superconductor_foundry_controller", "deep_freeze_hall_controller", "boil_off_turbine", "magnetic_collector",
        "frost_vent",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(DEEP_FREEZE)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("ice_mechanism")), true, false)
            .title("Deep Freeze")
            .description("Cold mechanisms, the cold network, cryo machines, structures and frozen decor")
            .register();

        var tag = helper.addToTag(DEEP_FREEZE);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
