package com.more_recipes.even_more_recipes.frontier2.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Frontier Workshop" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string
 * literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin. The tag screen only shows items that
 * have a scene, so listing an id before its scene is written is harmless.
 */
public final class Frontier2PonderTags {

    public static final ResourceLocation FRONTIER2 = KineticPonder.id("frontier2");

    private Frontier2PonderTags() {}

    /** Every item with a Frontier Workshop scene: add new ones here as well as in {@link Frontier2PonderScenes}. */
    public static final String[] FRONTIER2_ITEMS = {
        // fibre, cloth and rope
        "flax_seeds", "hemp_seeds", "retting_tank", "spinning_wheel", "retted_flax", "retted_hemp", "linen_thread", "hemp_twine",
        "wool_yarn", "retting_liquor_bucket",
        "mechanical_loom", "linen_cloth", "hemp_cloth", "wool_cloth", "sailcloth", "rope_walk", "rope", "rope_coil", "tarred_rope",
        "rope_ladder",
        // leather and gear
        "cobbler_bench", "tanning_vat", "leather_strap", "leather_belt", "hardened_leather", "hardened_leather_helmet",
        "hardened_leather_chestplate", "hardened_leather_leggings", "hardened_leather_boots",
        "fletchers_bench", "copper_arrow", "galvanized_arrow", "calloy_arrow", "quiver", "satchel", "waterskin",
        "galvanized_iron_pickaxe", "galvanized_iron_chestplate", "brass_pickaxe", "brass_chestplate",
        // woodworks and masonry
        "wood_chipper", "planer", "wood_chips", "chip_briquette", "veneer", "glued_veneer", "plywood_sheet", "plywood",
        "coopers_bench", "stone_dresser", "wooden_barrel", "barrel_stave", "iron_hoop", "ashlar", "ashlar_bricks",
        // mining
        "safety_lamp", "miners_headlamp", "ore_sounder", "mine_timber", "mine_timber_beam", "black_powder", "quarry_charge",
        // the twins
        "calloy_seed_oil_press", "calloy_mechanical_loom", "calloy_honey_extractor", "calloy_composter_drum",
        "compressed_mechanical_loom", "compressed_honey_extractor", "compressed_tanning_vat", "compressed_retting_tank",
        "compressed_spinning_wheel", "compressed_rope_walk", "compressed_cobbler_bench", "compressed_fletchers_bench",
        "compressed_wood_chipper", "compressed_planer", "compressed_coopers_bench", "compressed_stone_dresser",
        "supercompressed_mechanical_loom", "supercompressed_honey_extractor", "supercompressed_tanning_vat",
        "supercompressed_retting_tank", "supercompressed_spinning_wheel", "supercompressed_rope_walk",
        "supercompressed_cobbler_bench", "supercompressed_fletchers_bench", "supercompressed_wood_chipper",
        "supercompressed_planer", "supercompressed_coopers_bench", "supercompressed_stone_dresser",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FRONTIER2)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("spinning_wheel")), true, false)
            .title("Frontier Workshop")
            .description("Growing fibre, spinning, weaving and rope, leather and gear, woodworking and masonry, mine lamps and quarry charges, and the Calloy and Compressed twins of the Workshop machines")
            .register();

        var frontier2 = helper.addToTag(FRONTIER2);
        for (String item : FRONTIER2_ITEMS)
            frontier2.add(KineticPonder.id(item));
    }
}
