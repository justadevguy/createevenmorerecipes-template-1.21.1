package com.more_recipes.even_more_recipes.industry.ponder;

import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Industry" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class IndustryPonderTags {

    public static final ResourceLocation INDUSTRY = KineticPonder.id("industry");

    private IndustryPonderTags() {}

    /** Every item with an Industry scene: add new ones here as well as in {@link IndustryPonderScenes}. */
    public static final String[] INDUSTRY_ITEMS = {
        "steel_crucible", "compressed_steel_crucible", "heat_exchanger",
        "distillation_column", "distillation_segment", "flare_stack",
        "distillation_condenser", "distillation_valve",
        "compressed_distillation_column", "compressed_distillation_segment",
        "cryo_chiller", "compressed_cryo_chiller", "red_hot_steel_sheet", "hardened_steel_sheet",
        "salvager", "compressed_salvager", "enchantment_extractor",
        "pressure_forge", "mechanism_fabricator",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(INDUSTRY)
            .addToIndex()
            .item(Crucibles.CRUCIBLE.get(), true, false)
            .title("Industry")
            .description("Steel and Blazesteel machines which melt, distil, quench, salvage and forge")
            .register();

        var industry = helper.addToTag(INDUSTRY);
        for (String item : INDUSTRY_ITEMS)
            industry.add(KineticPonder.id(item));
    }
}
