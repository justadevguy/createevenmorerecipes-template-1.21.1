package com.more_recipes.even_more_recipes.fluids2.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BreweryScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Fluid Expansion II Brewery and Finishes scenes on the registry ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (checklist in that class's javadoc): structures are written by
 * {@code tools/ponder/fluids2_brewery.py} (files {@code ponder/fluids2/<name>.nbt}), text is read by
 * {@code tools/gen_ponder_lang.py} from {@code fluids2/ponder}. Scene ids are prefixed {@code fluids2/}.
 */
public final class BreweryPonderScenes {

    private BreweryPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = BreweryPonderTags.BREWERY;
        helper.forComponents(id("brewing_kettle"), id("compressed_brewing_kettle"), id("parallel_brewing_kettle"),
                id("routed_brewing_kettle"), id("oak_cask"), id("spruce_cask"), id("dark_oak_cask"), id("cherry_cask"),
                id("acacia_cask"), id("large_cask"), id("beverage_tap"))
            .addStoryBoard("fluids2/brewing_aging", BreweryScenes::brewingAging, tag);
        helper.forComponents(id("juice_press"), id("compressed_juice_press"), id("carbonator"))
            .addStoryBoard("fluids2/juice_carbonator", BreweryScenes::juiceCarbonator, tag);
        helper.forComponents(id("injection_molder"), id("compressed_injection_molder"), id("parallel_injection_molder"),
                id("routed_injection_molder"), id("fiberglass_layup_table"))
            .addStoryBoard("fluids2/polymers_layup", BreweryScenes::polymersLayup, tag);
        helper.forComponents(id("spray_painter"))
            .addStoryBoard("fluids2/spray_painter", BreweryScenes::sprayPainter, tag);
    }
}
