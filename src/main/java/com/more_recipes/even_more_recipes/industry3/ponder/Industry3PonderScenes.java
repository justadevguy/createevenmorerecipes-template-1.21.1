package com.more_recipes.even_more_recipes.industry3.ponder;

import com.more_recipes.even_more_recipes.industry3.ponder.scenes.FrameScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Industry III scenes ({@code industry3/tower}, {@code industry3/line}, {@code industry3/hall}), one per
 * framework shape, on every controller and segment of that shape. Called from {@code KineticPonderScenes.register}.
 * Structures: {@code tools/ponder/industry3.py} ({@code assets/createevenmorerecipes/ponder/industry3_*.nbt}); text is
 * numbered by {@code tools/gen_ponder_lang.py} from {@code scenes/*.java}. The scenes sit in the {@code infrastructure}
 * Ponder tag.
 */
public final class Industry3PonderScenes {

    private Industry3PonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        FrameScenes.register(helper);
    }
}
