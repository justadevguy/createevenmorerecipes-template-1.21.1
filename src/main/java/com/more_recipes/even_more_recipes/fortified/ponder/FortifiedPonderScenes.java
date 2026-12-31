package com.more_recipes.even_more_recipes.fortified.ponder;

import com.more_recipes.even_more_recipes.fortified.ponder.scenes.FortifiedScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fortified Steel scenes ({@code fortified/nitriding}, {@code fortified/decor}). Called from
 * {@code KineticPonderScenes.register}. Structures: {@code tools/ponder/fortified.py}
 * ({@code assets/createevenmorerecipes/ponder/fortified/*.nbt}); text is numbered by {@code tools/gen_ponder_lang.py} from
 * {@code scenes/*.java}. The nitriding scene sits in the Industry tag, the decor scene in the Infrastructure tag.
 */
public final class FortifiedPonderScenes {

    private FortifiedPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        FortifiedScenes.register(helper);
    }
}
