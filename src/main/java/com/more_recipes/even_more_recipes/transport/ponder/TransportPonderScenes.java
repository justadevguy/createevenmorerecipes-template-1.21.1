package com.more_recipes.even_more_recipes.transport.ponder;

import com.more_recipes.even_more_recipes.transport.ponder.scenes.TransportScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Transportation and Storage scenes (transport_chute, transport_vault, transport_belt). Called from
 * {@code KineticPonderScenes.register}. Structures: {@code tools/ponder/transport.py}; text is numbered by
 * {@code tools/gen_ponder_lang.py} from {@code scenes/*.java}. The scenes sit in the {@code infrastructure} Ponder tag.
 */
public final class TransportPonderScenes {

    private TransportPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        TransportScenes.register(helper);
    }
}
