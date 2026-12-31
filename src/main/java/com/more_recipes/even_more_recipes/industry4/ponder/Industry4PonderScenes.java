package com.more_recipes.even_more_recipes.industry4.ponder;

import com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4Scenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Industry IV scenes ({@code industry4/chain}, {@code industry4/mills}, {@code industry4/fluid_machines})
 * on the base and Compressed block of each kind. Called from {@code KineticPonderScenes.register}. Structures:
 * {@code tools/ponder/industry4.py} ({@code assets/createevenmorerecipes/ponder/industry4/*.nbt}); text is numbered by
 * {@code tools/gen_ponder_lang.py} from {@code scenes/*.java}. The scenes sit in the {@code industry} Ponder tag.
 */
public final class Industry4PonderScenes {

    private Industry4PonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        Industry4Scenes.register(helper);
        com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4DecorScenes.register(helper);
        com.more_recipes.even_more_recipes.industry4.ponder.scenes.CryosteelScenes.register(helper);
    }
}
