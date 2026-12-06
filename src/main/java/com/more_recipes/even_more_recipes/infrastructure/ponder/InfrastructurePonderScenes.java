package com.more_recipes.even_more_recipes.infrastructure.ponder;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Infrastructure scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/infrastructure_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene
 * ids are prefixed {@code infrastructure/} and their structures are
 * {@code assets/createevenmorerecipes/ponder/infrastructure/<name>.nbt}.
 * <p>
 * Each scene group (one class in {@code scenes/}) registers itself with ONE line under its own comment, so parallel
 * branches only add lines.
 */
public final class InfrastructurePonderScenes {

    private InfrastructurePonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        // P1 Fluid instruments, Faucet
        com.more_recipes.even_more_recipes.infrastructure.ponder.scenes.InstrumentScenes.register(helper);

        // P2 Water, fire safety, Steam Vent, Incinerator, E-Stop
        com.more_recipes.even_more_recipes.infrastructure.ponder.scenes.SafetyScenes.register(helper);

        // P3 Smokestacks, Blast Door, Silo, Drum, Weighbridge
        com.more_recipes.even_more_recipes.infrastructure.ponder.scenes.HeavyScenes.register(helper);

    }
}
