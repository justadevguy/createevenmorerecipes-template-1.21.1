package com.more_recipes.even_more_recipes.redstone.ponder;

import com.more_recipes.even_more_recipes.redstone.ponder.scenes.GadgetScenes;
import com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatScenes;
import com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Redstone Synthesis scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/redstone_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids
 * are prefixed {@code redstone/} and their structures are {@code assets/createevenmorerecipes/ponder/redstone/<name>.nbt}.
 * <p>
 * Each scene group registers itself in one static method, so parallel branches only add scenes to their own group:
 * {@link HeatScenes} (Cinnabar Retort, Mercury Still), {@link SteelScenes} (Amalgamator, Charge Infuser, Stabilizing
 * Bath), {@link GadgetScenes} (Mercury Tilt Switch, Capacitor Bank, Signal Amplifier).
 */
public final class RedstonePonderScenes {

    private RedstonePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        HeatScenes.register(helper);
        SteelScenes.register(helper);
        GadgetScenes.register(helper);
    }
}
