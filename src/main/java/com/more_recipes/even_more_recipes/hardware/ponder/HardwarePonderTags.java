package com.more_recipes.even_more_recipes.hardware.ponder;

import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import com.more_recipes.even_more_recipes.workshop.sifter.GeneratedMeshes;

/**
 * The "Hardware" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its block exists is harmless.
 */
public final class HardwarePonderTags {

    public static final ResourceLocation HARDWARE = KineticPonder.id("hardware");

    private HardwarePonderTags() {}

    /** Every item with a Hardware scene: add new ones here as well as in {@link HardwarePonderScenes}. */
    public static final String[] HARDWARE_ITEMS = {
        "coil_winder", "compressed_coil_winder", "parallel_coil_winder", "routed_coil_winder",
        "bronze_bearing_kit", "steel_bearing_kit", "steel_gearset", "hardened_gearset", "fortified_steel_bearing_kit", "fortified_steel_gearset", "carbon_steel_bearing_kit", "carbon_steel_gearset", "cryosteel_bearing_kit", "cryosteel_gearset", "superconducting_gearset", "spring_loader",
        "advanced_spring_loader", "cryo_spring_loader",
        "nail_gun", "rivet_gun", "bolt_driver",
        "plate_die", "frame_die", "shell_die", "rail_die",
        "iron_hob", "bronze_hob", "steel_hob", "blazesteel_hob",
        "string_mesh", "netting_mesh", "iron_mesh", "bronze_mesh", "steel_mesh", "blazesteel_mesh", "titanium_mesh", "cryosteel_mesh", "coarse_mesh", "fine_mesh", "magnetic_mesh", "silk_mesh",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(HARDWARE)
            .addToIndex()
            .item(Hardware.STEEL_BALL_BEARING.get(), true, false)
            .title("Hardware")
            .description("Small parts at work: coil wire and springs, machine upgrades, nail guns and tool repairs")
            .register();

        var hardware = helper.addToTag(HARDWARE);
        for (String item : HARDWARE_ITEMS)
            hardware.add(KineticPonder.id(item));
        GeneratedMeshes.ITEMS.forEach(mesh -> hardware.add(mesh.getId()));
    }
}
