package com.more_recipes.even_more_recipes.deepfreeze.ponder;

import com.more_recipes.even_more_recipes.deepfreeze.ponder.scenes.DeepFreezeScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Ponder scenes of Deep Freeze. Called from {@code KineticPonderScenes.register}. Structures: {@code tools/ponder/deepfreeze.py};
 * text is numbered by {@code tools/gen_ponder_lang.py} from {@code scenes/*.java}.
 */
public final class DeepFreezePonderScenes {

    private DeepFreezePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        DeepFreezeScenes.register(helper);
    }
}
