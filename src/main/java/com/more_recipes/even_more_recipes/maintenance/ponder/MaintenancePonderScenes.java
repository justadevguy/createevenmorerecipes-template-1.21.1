package com.more_recipes.even_more_recipes.maintenance.ponder;

import com.more_recipes.even_more_recipes.maintenance.ponder.scenes.MaintenanceScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Maintenance scenes on the ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line). Scene ids are {@code maintenance/<name>}, structures
 * {@code assets/createevenmorerecipes/ponder/maintenance/<name>.nbt} from {@code tools/ponder/maintenance.py}; the text
 * is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class MaintenancePonderScenes {

    private MaintenancePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        MaintenanceScenes.register(helper);
        com.more_recipes.even_more_recipes.maintenance.ponder.scenes.BoosterScenes.register(helper);
    }
}
