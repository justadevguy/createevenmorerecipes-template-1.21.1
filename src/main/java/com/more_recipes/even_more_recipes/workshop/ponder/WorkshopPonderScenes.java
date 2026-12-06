package com.more_recipes.even_more_recipes.workshop.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.workshop.ponder.scenes.CollectionScenes;
import com.more_recipes.even_more_recipes.workshop.ponder.scenes.OilScenes;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Workshop scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (the mod has one Ponder plugin); the checklist for adding a scene is in that
 * class's javadoc, except that Workshop structures live in {@code tools/ponder/workshop_*.py} (one module per group)
 * instead of {@code tools/gen_ponder_structures.py} itself.
 * <p>
 * One block per scene group, each scene class holding that group's scenes. A scene may also be registered on Create's
 * or vanilla items it explains ({@code ResourceLocation.withDefaultNamespace("furnace")}, {@code create("blaze_burner")}):
 * Ponder lists it next to their own scenes. Add our item ids to {@link WorkshopPonderTags} too.
 */
public final class WorkshopPonderScenes {

    private WorkshopPonderScenes() {}

    /** A registry id in Create's namespace, for scenes also shown on Create's items. */
    static ResourceLocation create(String path) {
        return ResourceLocation.fromNamespaceAndPath("create", path);
    }

    /** A registry id in Minecraft's namespace, for scenes also shown on vanilla items. */
    static ResourceLocation vanilla(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = WorkshopPonderTags.WORKSHOP;

        // ---- A. Oil and fuel (OilScenes) ----
        helper.forComponents(id("seed_oil_press"), id("compressed_seed_oil_press"))
            .addStoryBoard("seed_oil_press", OilScenes::seedOilPress, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(create("blaze_burner"), id("seed_oil_press"), id("composter_drum"))
            .addStoryBoard("blaze_burner_liquid_fuel", OilScenes::blazeBurnerLiquidFuel, tag);
        helper.forComponents(id("bellows"), vanilla("furnace"), vanilla("blast_furnace"), vanilla("smoker"), vanilla("campfire"))
            .addStoryBoard("bellows", OilScenes::bellows, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("coke_oven_controller"), id("coke_oven_bricks"), id("coke_oven_valve"), id("coke"),
                id("coke_block"))
            .addStoryBoard("coke_oven", OilScenes::cokeOven, tag);
        helper.forComponents(id("compressed_coke_oven_controller"), id("compressed_coke_oven_bricks"),
                id("compressed_coke_oven_valve"))
            .addStoryBoard("compressed_coke_oven", OilScenes::compressedCokeOven, tag);
        helper.forComponents(id("treated_planks"), id("treated_stairs"), id("treated_slab"), id("treated_fence"),
                id("treated_fence_gate"), id("treated_wood_casing"))
            .addStoryBoard("treated_wood", OilScenes::treatedWood, tag);

        // ---- B. Textiles and farming (FarmScenes) ----

        // ---- C. Metalwork (MetalworkScenes) ----

        // ---- D. Collection (CollectionScenes) ----
        helper.forComponents(id("kinetic_sifter"), id("compressed_kinetic_sifter"), id("string_mesh"), id("netting_mesh"),
                id("iron_mesh"), id("bronze_mesh"))
            .addStoryBoard("kinetic_sifter", CollectionScenes::kineticSifter, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("honey_extractor"))
            .addStoryBoard("honey_extractor", CollectionScenes::honeyExtractor, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("apiary_frame"), id("full_apiary_frame"), vanilla("beehive"), vanilla("bee_nest"))
            .addStoryBoard("apiary_frame", CollectionScenes::apiaryFrame, tag);
        helper.forComponents(id("andesite_item_vacuum"), id("brass_item_vacuum"))
            .addStoryBoard("item_vacuum", CollectionScenes::itemVacuum, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
        helper.forComponents(id("mechanical_fisher"), id("compressed_mechanical_fisher"))
            .addStoryBoard("mechanical_fisher", CollectionScenes::mechanicalFisher, AllCreatePonderTags.KINETIC_APPLIANCES, tag);
    }
}
