package com.more_recipes.even_more_recipes.bitsbobs.ponder;

import com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.DriveScenes;
import com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.PartsMachineScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Bits & Bobs scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line, like Hardware's). Scene ids are {@code bitsbobs/<name>} and their
 * structures {@code assets/createevenmorerecipes/ponder/bitsbobs/<name>.nbt}, written by {@code tools/ponder/bitsbobs.py};
 * the text is read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class BitsBobsPonderScenes {

    private BitsBobsPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PartsMachineScenes.register(helper);
        DriveScenes.register(helper);
    }
}
