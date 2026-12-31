package com.more_recipes.even_more_recipes.bitsbobs.ponder;

import com.more_recipes.even_more_recipes.bitsbobs.BitsBobs;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Bits & Bobs" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class BitsBobsPonderTags {

    public static final ResourceLocation BITS_BOBS = KineticPonder.id("bits_bobs");

    private BitsBobsPonderTags() {}

    /** Every item with a Bits & Bobs scene: add new ones here as well as in {@link BitsBobsPonderScenes}. */
    public static final String[] BITS_BOBS_ITEMS = {
        "washer_punch", "cold_header", "thread_roller", "wire_former", "gear_shaper", "ring_roller", "bearing_assembler",
        "micro_moulder", "kitting_bench", "plating_barrel", "riveting_station",
        "compressed_washer_punch", "compressed_cold_header", "compressed_thread_roller", "compressed_wire_former",
        "compressed_gear_shaper", "compressed_ring_roller", "compressed_bearing_assembler",
        "worm_drive", "screw_jack", "fastener_deployer",
        "sprocket_chain_drive", "titanium_sprocket_chain_drive", "carbon_steel_sprocket_chain_drive",
        "roller_bearing_kit", "worm_gearset", "seal_kit",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(BITS_BOBS)
            .addToIndex()
            .item(BitsBobs.PARTS.get("steel_washer").get(), true, false)
            .title("Bits & Bobs")
            .description("Small parts and what they build: part machines, packs and plating, drives, jacks and chain drives")
            .register();

        var tag = helper.addToTag(BITS_BOBS);
        for (String item : BITS_BOBS_ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
