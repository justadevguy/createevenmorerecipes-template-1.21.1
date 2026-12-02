package com.more_recipes.even_more_recipes.compressed_engine;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/**
 * Recoloured copies of the steam engine's moving parts (piston, linkage, shaft connector).
 * Create's engine renderer and Flywheel visual are reused; mixins swap in these models for compressed engines.
 */
public final class CompressedEnginePartials {

    public static final PartialModel PISTON = partial("piston");
    public static final PartialModel LINKAGE = partial("linkage");
    public static final PartialModel CONNECTOR = partial("shaft_connector");

    private static final Map<PartialModel, PartialModel> SWAPS = Map.of(
        AllPartialModels.ENGINE_PISTON, PISTON,
        AllPartialModels.ENGINE_LINKAGE, LINKAGE,
        AllPartialModels.ENGINE_CONNECTOR, CONNECTOR);

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    /** The compressed version of one of Create's engine partials (or the same partial if there is none). */
    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(
            CreateEvenMoreRecipes.MODID, "block/compressed_steam_engine/" + name));
    }

    private CompressedEnginePartials() {}
}
