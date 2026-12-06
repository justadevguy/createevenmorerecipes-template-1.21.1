package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The Frontier update's Andesite tier: Jaw Crusher, Debarker, Tanning Vat, Pottery Kiln, Horse Gin scenes. Structures: {@code tools/ponder/frontier_*.py}
 * ({@code assets/createevenmorerecipes/ponder/frontier/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand.
 */
public final class AndesiteScenes {

    private AndesiteScenes() {}

    /** Called from {@code FrontierPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    }
}
