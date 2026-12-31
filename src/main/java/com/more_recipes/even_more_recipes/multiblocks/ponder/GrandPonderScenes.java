package com.more_recipes.even_more_recipes.multiblocks.ponder;

import com.more_recipes.even_more_recipes.multiblocks.ponder.scenes.GrandScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Ponder scenes of the Grand Multiblocks (More Multiblocks, chat 7). Structures: {@code tools/ponder/multiblocks.py}
 * ({@code ponder/multiblocks_*.nbt}); text is numbered by {@code tools/gen_ponder_lang.py} from {@code scenes/*.java}.
 * The scenes sit in the {@code infrastructure} Ponder tag.
 */
public final class GrandPonderScenes {

    private GrandPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        GrandScenes.register(helper);
    }
}
