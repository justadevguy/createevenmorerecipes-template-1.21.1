package com.more_recipes.even_more_recipes.frontier2.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2MoreScenes;
import com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2Scenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Frontier Workshop scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (checklist in that class's javadoc): structures are written by
 * {@code tools/ponder/frontier2.py} (files {@code ponder/frontier2/<name>.nbt}), text is read by {@code tools/gen_ponder_lang.py}
 * from {@code frontier2/ponder}. Scene ids are prefixed {@code frontier2/}.
 */
public final class Frontier2PonderScenes {

    private Frontier2PonderScenes() {}

    /** A plain machine with its Calloy twin (when it has one) and its Compressed and Supercompressed twins (see {@code Tiers}). */
    private static List<ResourceLocation> machine(String machine, boolean calloy, boolean compressed) {
        List<ResourceLocation> ids = new ArrayList<>();
        ids.add(id(machine));
        if (calloy)
            ids.add(id("calloy_" + machine));
        if (compressed) {
            ids.add(id("compressed_" + machine));
            ids.add(id("supercompressed_" + machine));
        }
        return ids;
    }

    private static List<ResourceLocation> plain(String... ids) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : ids)
            list.add(id(name));
        return list;
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = Frontier2PonderTags.FRONTIER2;

        List<ResourceLocation> fibre = machine("retting_tank", false, true);
        fibre.addAll(machine("spinning_wheel", false, true));
        fibre.addAll(plain("flax_seeds", "hemp_seeds", "retted_flax", "retted_hemp", "linen_thread", "hemp_twine", "wool_yarn",
            "retting_liquor_bucket"));
        helper.forComponents(fibre)
            .addStoryBoard("frontier2/fibre_line", Frontier2Scenes::fibreLine, tag);

        List<ResourceLocation> cloth = machine("mechanical_loom", true, true);
        cloth.addAll(machine("rope_walk", false, true));
        cloth.addAll(plain("linen_cloth", "hemp_cloth", "wool_cloth", "sailcloth", "rope_coil", "tarred_rope", "rope_ladder"));
        helper.forComponents(cloth)
            .addStoryBoard("frontier2/cloth_rope", Frontier2Scenes::clothRope, tag);

        List<ResourceLocation> leather = machine("cobbler_bench", false, true);
        leather.addAll(machine("tanning_vat", false, true));
        leather.addAll(plain("leather_strap", "leather_belt", "hardened_leather", "hardened_leather_helmet",
            "hardened_leather_chestplate", "hardened_leather_leggings", "hardened_leather_boots"));
        helper.forComponents(leather)
            .addStoryBoard("frontier2/cobbler_leather", Frontier2Scenes::cobblerLeather, tag);

        List<ResourceLocation> gear = machine("fletchers_bench", false, true);
        gear.addAll(plain("copper_arrow", "galvanized_arrow", "calloy_arrow", "quiver", "satchel", "waterskin",
            "galvanized_iron_pickaxe", "galvanized_iron_chestplate", "brass_pickaxe", "brass_chestplate"));
        helper.forComponents(gear)
            .addStoryBoard("frontier2/fletcher_gear", Frontier2Scenes::fletcherGear, tag);

        List<ResourceLocation> chipper = machine("wood_chipper", false, true);
        chipper.addAll(machine("planer", false, true));
        chipper.addAll(plain("wood_chips", "chip_briquette", "veneer", "glued_veneer", "plywood_sheet", "plywood"));
        helper.forComponents(chipper)
            .addStoryBoard("frontier2/chipper_planer", Frontier2MoreScenes::chipperPlaner, tag);

        List<ResourceLocation> cooper = machine("coopers_bench", false, true);
        cooper.addAll(machine("stone_dresser", false, true));
        cooper.addAll(plain("wooden_barrel", "barrel_stave", "iron_hoop", "ashlar", "ashlar_bricks"));
        helper.forComponents(cooper)
            .addStoryBoard("frontier2/cooper_dresser", Frontier2MoreScenes::cooperDresser, tag);

        helper.forComponents(plain("safety_lamp", "miners_headlamp", "ore_sounder", "mine_timber", "mine_timber_beam"))
            .addStoryBoard("frontier2/mine_lamps", Frontier2MoreScenes::mineLamps, tag);

        helper.forComponents(plain("black_powder", "quarry_charge"))
            .addStoryBoard("frontier2/quarry_charge", Frontier2MoreScenes::quarryCharge, tag);

        // the twins: Calloy twins of four machines, and the Compressed twins of the Workshop machines of the update
        List<ResourceLocation> twins = plain("calloy_seed_oil_press", "calloy_honey_extractor", "calloy_composter_drum");
        twins.addAll(machine("mechanical_loom", true, true).subList(1, 4));
        twins.addAll(machine("honey_extractor", false, true).subList(1, 3));
        for (String name : new String[] {"tanning_vat", "retting_tank", "spinning_wheel", "rope_walk", "cobbler_bench",
            "fletchers_bench", "wood_chipper", "planer", "coopers_bench", "stone_dresser"})
            twins.addAll(machine(name, false, true).subList(1, 3));
        helper.forComponents(twins)
            .addStoryBoard("frontier2/tier_twins", Frontier2MoreScenes::tierTwins, tag);
    }
}
