package com.more_recipes.even_more_recipes.tacz.armory.ponder;

import com.more_recipes.even_more_recipes.tacz.armory.ponder.scenes.ArmoryScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Armory scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; structures are {@code tools/ponder/armory.py}
 * ({@code ponder/armory/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py} from this package too.
 */
public final class ArmoryPonderScenes {

    private ArmoryPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ArmoryScenes.register(helper);
    }
}
