package com.more_recipes.even_more_recipes.gemworks.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Gemworks scenes on the registry ids of the items they explain. Called from {@code KineticPonderScenes.register}:
 * structures are written by {@code tools/ponder/gemworks.py} (files {@code ponder/gemworks/<name>.nbt}), text is read by
 * {@code tools/gen_ponder_lang.py} from {@code gemworks/ponder}. Scene ids are prefixed {@code gemworks/}.
 */
public final class GemworksPonderScenes {

    private GemworksPonderScenes() {}

    private static List<ResourceLocation> plain(String... ids) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : ids)
            list.add(id(name));
        return list;
    }

    /** A machine with its Compressed and Supercompressed twins. */
    private static List<ResourceLocation> machine(String machine) {
        return plain(machine, "compressed_" + machine, "supercompressed_" + machine);
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = GemworksPonderTags.GEMWORKS;

        List<ResourceLocation> hpht = machine("hpht_press");
        hpht.addAll(plain("graphite", "graphite_block", "industrial_diamond_grit", "diamond_sandpaper"));
        helper.forComponents(hpht)
            .addStoryBoard("gemworks/hpht_line", GemworksScenes::hphtLine, tag);

        List<ResourceLocation> cvd = machine("cvd_reactor");
        cvd.addAll(plain("diamond_seed_plate", "lab_rough_diamond", "flawless_lab_rough_diamond"));
        helper.forComponents(cvd)
            .addStoryBoard("gemworks/cvd_reactor", GemworksScenes::cvdReactor, tag);

        List<ResourceLocation> verneuil = machine("verneuil_furnace");
        verneuil.addAll(plain("alumina", "ruby_dopant", "sapphire_dopant", "lab_rough_ruby", "lab_rough_sapphire"));
        helper.forComponents(verneuil)
            .addStoryBoard("gemworks/verneuil_furnace", GemworksScenes::verneuilFurnace, tag);

        List<ResourceLocation> lapidary = machine("lapidary_bench");
        lapidary.addAll(plain("diamond_cabochon", "diamond_brilliant", "diamond_flawless_brilliant", "ruby_lamp", "sapphire_glass",
            "ruby_lens_kit", "sapphire_lens_kit", "topaz_lens_kit", "diamond_lens_kit"));
        helper.forComponents(lapidary)
            .addStoryBoard("gemworks/lapidary_bench", GemworksScenes::lapidaryBench, tag);

        helper.forComponents(plain("compressed_hpht_press", "compressed_cvd_reactor", "compressed_verneuil_furnace",
            "compressed_lapidary_bench", "supercompressed_hpht_press", "supercompressed_cvd_reactor",
            "supercompressed_verneuil_furnace", "supercompressed_lapidary_bench"))
            .addStoryBoard("gemworks/tier_twins", GemworksScenes::tierTwins, tag);
    }
}
