package com.more_recipes.even_more_recipes.extension.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.extension.ponder.scenes.ExtensionScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Extension scenes on the ids of the items they explain. Called from
 * {@code KineticPonderScenes.register} (one line). Scene ids are {@code extensions/<name>}, structures
 * {@code assets/createevenmorerecipes/ponder/extensions/<name>.nbt} from {@code tools/ponder/extensions.py}; the text is
 * read by {@code tools/gen_ponder_lang.py} from the scene sources.
 */
public final class ExtensionPonderScenes {

    private ExtensionPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = ExtensionPonderTags.EXTENSIONS;
        helper.forComponents(ExtensionPonderTags.singleHostIds())
            .addStoryBoard("extensions/basics", ExtensionScenes::basics, tag);
        helper.forComponents(id("compressed_extension"), id("thermal_compressed_extension"))
            .addStoryBoard("extensions/compressed", ExtensionScenes::compressed, tag);
        helper.forComponents(id("extension_clutch"), id("extension_gauge"))
            .addStoryBoard("extensions/clutch_gauge", ExtensionScenes::clutchGauge, tag);
    }
}
