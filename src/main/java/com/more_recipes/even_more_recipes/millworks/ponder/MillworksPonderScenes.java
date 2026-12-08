package com.more_recipes.even_more_recipes.millworks.ponder;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Millworks scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register}; the checklist for adding a scene is in that class's javadoc (structures in
 * {@code tools/ponder/millworks_*.py}, text read by {@code tools/gen_ponder_lang.py} from this package too). Scene ids
 * are prefixed {@code millworks/} and their structures are {@code assets/createevenmorerecipes/ponder/millworks/<name>.nbt}.
 * <p>
 * Each scene group (one class in {@code scenes/}) registers itself with ONE line under its own comment, so parallel
 * branches only add lines.
 */
public final class MillworksPonderScenes {

    private MillworksPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        // P1 Steam, gas, kitchen, mills, water
        com.more_recipes.even_more_recipes.millworks.ponder.scenes.MillworksIndustryScenes.register(helper);

        // P2 Logistics, railway, kinetics, instruments
        com.more_recipes.even_more_recipes.millworks.ponder.scenes.MillworksLogisticsScenes.register(helper);

    }
}
