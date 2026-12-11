package com.more_recipes.even_more_recipes.tacz.armory.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.tacz.armory.Armory;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryKind;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Armory" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals).
 * Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class ArmoryPonderTags {

    public static final ResourceLocation ARMORY = KineticPonder.id("armory");

    private ArmoryPonderTags() {}

    /** Every item with an Armory scene (a listed id without a scene is harmless). */
    public static final String[] ARMORY_ITEMS = {
        "rifling_bench", "compressed_rifling_bench",
        "receiver_mill", "compressed_receiver_mill",
        "forge_fold_anvil", "compressed_forge_fold_anvil",
        "ordnance_filling_station", "compressed_ordnance_filling_station",
        "furniture_press", "optics_bench",
        "steel_rifling_die", "tool_steel_rifling_die", "carbide_rifling_die",
        "steel_end_mill", "tool_steel_end_mill", "carbide_end_mill",
        "weapon_rack", "armory_workbench",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(ARMORY)
            .addToIndex()
            .item(Armory.machine(ArmoryKind.RIFLING_BENCH).block().get(), true, false)
            .title("Armory")
            .description("Machines which rifle barrels, mill receivers, press furniture, grind optics, fill ordnance and forge blades into gun and weapon parts")
            .register();

        var armory = helper.addToTag(ARMORY);
        for (String item : ARMORY_ITEMS)
            armory.add(KineticPonder.id(item));
    }
}
