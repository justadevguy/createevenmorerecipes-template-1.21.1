package com.more_recipes.even_more_recipes.kinetic.ponder;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;

/**
 * Ponder (Create's animated tutorials) for the Kinetic tier: this mod's first Ponder plugin. Client only: the only
 * caller is {@code KineticClient.init()} and nothing here is touched by the server.
 * <p>
 * How the pieces fit:
 * <ul>
 * <li>{@link KineticPonderScenes} registers each scene on the registry id of the items it explains.</li>
 * <li>{@link KineticPonderTags} registers the "Kinetic Tier" Ponder tag and adds our items to Create's tags.</li>
 * <li>The scenes live in {@code scenes/}. Each is one method that names its structure, a vanilla structure template
 * at {@code assets/createevenmorerecipes/ponder/<name>.nbt} written by {@code tools/gen_ponder_structures.py}.</li>
 * <li>Text is localised through the lang file: {@code createevenmorerecipes.ponder.<scene id>.header} and
 * {@code .text_N} (N counts the scene's {@code .text(...)} calls in order), and
 * {@code createevenmorerecipes.ponder.tag.<tag>} / {@code .description}. Those lines are generated from the Java
 * sources by {@code tools/gen_ponder_lang.py} (it owns the {@code createevenmorerecipes.ponder.*} block at the end
 * of {@code en_us.json}), so run it after changing any scene text.</li>
 * </ul>
 * To add a scene, see the checklist in {@link KineticPonderScenes}.
 */
public final class KineticPonder {

    private KineticPonder() {}

    /** Registers the plugin; called while the client mod is being constructed, as Create does for its own. */
    public static void register() {
        PonderIndex.addPlugin(new KineticPonderPlugin());
    }

    /** A registry id in this mod's namespace: what scenes and tags are keyed on. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
