package com.more_recipes.even_more_recipes.quartz.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.quartz.rose.RoseQuartzBlocks;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Quartz Devices" Ponder tag of the Quartz update (its title and description are read by
 * {@code tools/gen_ponder_lang.py}, so keep them as plain string literals). Called from {@code KineticPonderTags.register}:
 * the mod has one Ponder plugin. The tag screen only shows items that have a scene.
 */
public final class QuartzDevicePonderTags {

    public static final ResourceLocation QUARTZ_DEVICES = KineticPonder.id("quartz_devices");

    private QuartzDevicePonderTags() {}

    /** Every item with a device scene: add new ones here as well as in {@link QuartzDevicePonderScenes}. */
    public static final String[] DEVICE_ITEMS = {
        "quartz_oscillator", "quartz_sequencer", "piezo_generator", "tesla_coil", "storm_engine",
        "growth_crystal", "greenhouse_controller", "sound_dampener", "onyx_ward", "null_field_generator",
        "prism_lamp", "crystal_chimes", "dispatch_core",
        "ender_receptacle", "ender_tuning_crystal", "ender_relay", "ender_lens", "ender_amplifier",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(QUARTZ_DEVICES)
            .addToIndex()
            .item(RoseQuartzBlocks.OSCILLATOR_ITEM.get(), true, false)
            .title("Quartz Devices")
            .description("Redstone clocks, storm power, greenhouses and wards built from quartz crystals")
            .register();

        var devices = helper.addToTag(QUARTZ_DEVICES);
        for (String item : DEVICE_ITEMS)
            devices.add(KineticPonder.id(item));
    }
}
