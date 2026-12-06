package com.more_recipes.even_more_recipes.hardware.ponder;

import com.more_recipes.even_more_recipes.hardware.ponder.scenes.CoilWinderScenes;
import com.more_recipes.even_more_recipes.hardware.ponder.scenes.NailGunScenes;
import com.more_recipes.even_more_recipes.hardware.ponder.scenes.RepairScenes;
import com.more_recipes.even_more_recipes.hardware.ponder.scenes.UpgradeScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Hardware scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line, like Fabrication's). Scene ids are {@code hardware/<name>} and their
 * structures {@code assets/createevenmorerecipes/ponder/hardware/<name>.nbt}, written by
 * {@code tools/ponder/hardware_*.py}; the text is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class HardwarePonderScenes {

    private HardwarePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        CoilWinderScenes.register(helper);
        UpgradeScenes.register(helper);
        NailGunScenes.register(helper);
        RepairScenes.register(helper);
    }
}
