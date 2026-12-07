package com.more_recipes.even_more_recipes.lubrication.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.lubrication.oiler.DripOilers;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Lubrication" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its block exists is harmless.
 */
public final class LubricationPonderTags {

    public static final ResourceLocation LUBRICATION = KineticPonder.id("lubrication");

    private LubricationPonderTags() {}

    /** Every item with a Lubrication scene: add new ones here as well as in {@link LubricationPonderScenes}. */
    public static final String[] LUBRICATION_ITEMS = {
        "drip_oiler", "compressed_drip_oiler", "oil_can", "steel_oil_can",
        "grease", "gear_grease", "synthetic_grease", "blazing_grease",
        "central_lubricator",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(LUBRICATION)
            .addToIndex()
            .item(DripOilers.DRIP_OILER_ITEM.get(), true, false)
            .title("Lubrication")
            .description("Oil and grease for faster machines: Drip Oilers, Oil Cans, greases and the Central Lubricator")
            .register();

        var lubrication = helper.addToTag(LUBRICATION);
        for (String item : LUBRICATION_ITEMS)
            lubrication.add(KineticPonder.id(item));
    }
}
