package com.more_recipes.even_more_recipes.workshop.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.more_recipes.even_more_recipes.workshop.ponder.scenes.GeneratedMachineScenes;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import com.more_recipes.even_more_recipes.workshop.gravel.GeneratedGravels;
import com.more_recipes.even_more_recipes.workshop.sifter.GeneratedMeshes;

/**
 * The "Workshop" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals), and Workshop items added to Create's own tags. Called from {@code KineticPonderTags.register}:
 * the mod has one Ponder plugin.
 */
public final class WorkshopPonderTags {

    public static final ResourceLocation WORKSHOP = KineticPonder.id("workshop");

    private WorkshopPonderTags() {}

    /** Every one of our items with a Workshop scene: add new ones here as well as in {@link WorkshopPonderScenes}. */
    public static final String[] WORKSHOP_ITEMS = {
        // A. Oil and fuel
        "seed_oil_press", "compressed_seed_oil_press",
        "bellows", "coke_oven_controller", "coke_oven_bricks", "coke_oven_valve", "coke", "coke_block",
        "compressed_coke_oven_controller", "compressed_coke_oven_bricks", "compressed_coke_oven_valve",
        "treated_planks", "treated_stairs", "treated_slab", "treated_fence", "treated_fence_gate", "treated_wood_casing",
        // B. Textiles and farming
        "mechanical_loom", "canvas", "waterproof_canvas", "netting", "rope", "composter_drum", "compressed_composter_drum",
        "rich_compost", "composted_soil", "peat", "dried_peat",
        // C. Metalwork
        "trip_anvil", "trip_hammer", "compressed_trip_hammer", "parallel_trip_hammer", "routed_trip_hammer",
        "compressed_parallel_trip_hammer", "grinding_wheel",
        // D. Collection
        "kinetic_sifter", "compressed_kinetic_sifter", "string_mesh", "netting_mesh", "iron_mesh", "bronze_mesh",
        "steel_mesh", "blazesteel_mesh", "titanium_mesh", "cryosteel_mesh", "coarse_mesh", "fine_mesh", "magnetic_mesh", "silk_mesh", "tuff_gravel", "deepslate_gravel", "blackstone_gravel", "calcite_gravel",
        "ochrum_gravel", "veridium_gravel", "asurine_gravel", "crimsite_gravel",
        "granite_gravel", "diorite_gravel", "andesite_gravel", "dripstone_gravel", "limestone_gravel", "scoria_gravel",
        "scorchia_gravel", "netherrack_gravel", "basalt_gravel", "end_stone_gravel",
        "honey_extractor", "apiary_frame", "full_apiary_frame",
        "andesite_item_vacuum", "brass_item_vacuum", "compressed_item_vacuum", "mechanical_fisher", "compressed_mechanical_fisher",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(WORKSHOP)
            .addToIndex()
            .item(OilPresses.PRESS.item().get(), true, false)
            .title("Workshop")
            .description("Early and mid-game machines which press, weave, sift, compost, fish, forge and bake")
            .register();

        var workshop = helper.addToTag(WORKSHOP);
        for (String item : WORKSHOP_ITEMS)
            workshop.add(KineticPonder.id(item));
        GeneratedMeshes.ITEMS.forEach(mesh -> workshop.add(mesh.getId()));
        GeneratedGravels.ITEMS.forEach(gravel -> workshop.add(gravel.getId()));
        for (String item : GeneratedMachineScenes.ITEMS)
            workshop.add(KineticPonder.id(item));

        // Create's own tags: one block per group.
        // A. Oil and fuel
        helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
            .add(KineticPonder.id("seed_oil_press"))
            .add(KineticPonder.id("compressed_seed_oil_press"));
        helper.addToTag(AllCreatePonderTags.FLUIDS)
            .add(KineticPonder.id("seed_oil_press"))
            .add(KineticPonder.id("compressed_seed_oil_press"));
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
            .add(KineticPonder.id("seed_oil_press"))
            .add(KineticPonder.id("compressed_seed_oil_press"));
        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("seed_oil_press"))
            .add(KineticPonder.id("compressed_seed_oil_press"));
        helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
            .add(KineticPonder.id("bellows"));
        helper.addToTag(AllCreatePonderTags.FLUIDS)
            .add(KineticPonder.id("coke_oven_valve"))
            .add(KineticPonder.id("compressed_coke_oven_valve"));
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
            .add(KineticPonder.id("coke_oven_controller"))
            .add(KineticPonder.id("coke_oven_valve"))
            .add(KineticPonder.id("compressed_coke_oven_controller"))
            .add(KineticPonder.id("compressed_coke_oven_valve"));
        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("coke_oven_controller"))
            .add(KineticPonder.id("compressed_coke_oven_controller"));
        helper.addToTag(AllCreatePonderTags.DECORATION)
            .add(KineticPonder.id("treated_planks"))
            .add(KineticPonder.id("treated_stairs"))
            .add(KineticPonder.id("treated_slab"))
            .add(KineticPonder.id("treated_fence"))
            .add(KineticPonder.id("treated_fence_gate"))
            .add(KineticPonder.id("treated_wood_casing"));
        // B. Textiles and farming
        helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
            .add(KineticPonder.id("mechanical_loom"))
            .add(KineticPonder.id("composter_drum"))
            .add(KineticPonder.id("compressed_composter_drum"));
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
            .add(KineticPonder.id("mechanical_loom"))
            .add(KineticPonder.id("composter_drum"))
            .add(KineticPonder.id("compressed_composter_drum"));
        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("mechanical_loom"))
            .add(KineticPonder.id("composter_drum"))
            .add(KineticPonder.id("compressed_composter_drum"));
        helper.addToTag(AllCreatePonderTags.FLUIDS)
            .add(KineticPonder.id("composter_drum"))
            .add(KineticPonder.id("compressed_composter_drum"));
        // C. Metalwork
        for (String hammer : new String[] {"trip_hammer", "compressed_trip_hammer", "parallel_trip_hammer", "routed_trip_hammer",
            "compressed_parallel_trip_hammer"}) {
            helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES).add(KineticPonder.id(hammer));
            helper.addToTag(AllCreatePonderTags.ARM_TARGETS).add(KineticPonder.id(hammer));
        }
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS).add(KineticPonder.id("trip_anvil"));
        // D. Collection
        helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
            .add(KineticPonder.id("kinetic_sifter"))
            .add(KineticPonder.id("compressed_kinetic_sifter"))
            .add(KineticPonder.id("honey_extractor"))
            .add(KineticPonder.id("andesite_item_vacuum"))
            .add(KineticPonder.id("brass_item_vacuum"))
            .add(KineticPonder.id("galvanized_item_vacuum"))
            .add(KineticPonder.id("compressed_item_vacuum"))
            .add(KineticPonder.id("mechanical_fisher"))
            .add(KineticPonder.id("compressed_mechanical_fisher"));
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
            .add(KineticPonder.id("kinetic_sifter"))
            .add(KineticPonder.id("compressed_kinetic_sifter"))
            .add(KineticPonder.id("honey_extractor"))
            .add(KineticPonder.id("andesite_item_vacuum"))
            .add(KineticPonder.id("brass_item_vacuum"))
            .add(KineticPonder.id("galvanized_item_vacuum"))
            .add(KineticPonder.id("compressed_item_vacuum"))
            .add(KineticPonder.id("mechanical_fisher"))
            .add(KineticPonder.id("compressed_mechanical_fisher"));
        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
            .add(KineticPonder.id("kinetic_sifter"))
            .add(KineticPonder.id("compressed_kinetic_sifter"))
            .add(KineticPonder.id("honey_extractor"))
            .add(KineticPonder.id("andesite_item_vacuum"))
            .add(KineticPonder.id("brass_item_vacuum"))
            .add(KineticPonder.id("galvanized_item_vacuum"))
            .add(KineticPonder.id("compressed_item_vacuum"))
            .add(KineticPonder.id("mechanical_fisher"))
            .add(KineticPonder.id("compressed_mechanical_fisher"));
        helper.addToTag(AllCreatePonderTags.FLUIDS)
            .add(KineticPonder.id("honey_extractor"))
            .add(KineticPonder.id("mechanical_fisher"))
            .add(KineticPonder.id("compressed_mechanical_fisher"));
    }
}
