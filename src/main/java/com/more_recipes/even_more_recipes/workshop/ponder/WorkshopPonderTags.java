package com.more_recipes.even_more_recipes.workshop.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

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
        // B. Textiles and farming
        // C. Metalwork
        "trip_anvil", "trip_hammer", "compressed_trip_hammer", "parallel_trip_hammer", "routed_trip_hammer",
        "compressed_parallel_trip_hammer", "grinding_wheel",
        // D. Collection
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
        // B. Textiles and farming
        // C. Metalwork
        for (String hammer : new String[] {"trip_hammer", "compressed_trip_hammer", "parallel_trip_hammer", "routed_trip_hammer",
            "compressed_parallel_trip_hammer"}) {
            helper.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES).add(KineticPonder.id(hammer));
            helper.addToTag(AllCreatePonderTags.ARM_TARGETS).add(KineticPonder.id(hammer));
        }
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS).add(KineticPonder.id("trip_anvil"));
        // D. Collection
    }
}
