package com.more_recipes.even_more_recipes.components.ponder;

import com.more_recipes.even_more_recipes.components.Components;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Small Items" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: keep them plain string
 * literals). Called from {@code KineticPonderTags.register}.
 */
public final class ComponentsPonderTags {

    public static final ResourceLocation COMPONENTS = KineticPonder.id("components");

    private ComponentsPonderTags() {}

    /** Every item with a components scene: add new ones here as well as in {@link ComponentsPonderScenes}. */
    public static final String[] COMPONENT_ITEMS = {
        "component_assembler", "precision_assembler", "vacuum_sealer", "photonics_bench",
        "compressed_component_assembler", "compressed_precision_assembler", "compressed_vacuum_sealer", "compressed_photonics_bench",
        "multimeter", "infrared_thermometer", "pressure_probe", "laser_rangefinder", "gyro_compass",
        "servo_kit", "precision_servo_kit", "governor_kit", "precision_governor_kit",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(COMPONENTS)
            .addToIndex()
            .item(Components.ITEMS.get("resistor").get(), true, false)
            .title("Small Items")
            .description("Resistors, circuit boards and sensors: the component machines, handheld readers and servo kits")
            .register();

        var tag = helper.addToTag(COMPONENTS);
        for (String item : COMPONENT_ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
