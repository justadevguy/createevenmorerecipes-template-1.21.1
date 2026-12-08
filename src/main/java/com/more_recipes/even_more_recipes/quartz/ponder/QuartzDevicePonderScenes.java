package com.more_recipes.even_more_recipes.quartz.ponder;

import com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Quartz update's device scenes (Q16d) on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line, like Lubrication's). Scene ids and structures are
 * {@code quartz_devices_<name>} ({@code assets/createevenmorerecipes/ponder/quartz_devices_<name>.nbt}, written by
 * {@code tools/ponder/quartz_devices.py}); the text is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class QuartzDevicePonderScenes {

    private QuartzDevicePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        QuartzDeviceScenes.register(helper);
    }
}
