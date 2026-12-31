package com.more_recipes.even_more_recipes.advanced_gauge.client;

import java.util.EnumMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/**
 * Recoloured gauge panel models per tier (Advanced purple, Parallel red, Compressed Parallel crimson), swapped in by
 * FactoryPanelModelMixin. Models live under {@code block/<tier item id>/}.
 */
public final class GaugeTierPartials {

    private static final Map<GaugeTier, Map<PartialModel, PartialModel>> SWAPS = new EnumMap<>(GaugeTier.class);

    static {
        register(GaugeTier.ADVANCED, "advanced_factory_gauge");
        register(GaugeTier.CAST_IRON, "cast_iron_factory_gauge");
        register(GaugeTier.PARALLEL, "parallel_factory_gauge");
        register(GaugeTier.STEEL, "steel_factory_gauge");
        register(GaugeTier.COMPRESSED_PARALLEL, "compressed_parallel_factory_gauge");
        register(GaugeTier.TITANIUM, "titanium_factory_gauge");
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static PartialModel swap(PartialModel original, GaugeTier tier) {
        Map<PartialModel, PartialModel> swaps = SWAPS.get(tier);
        return swaps == null ? original : swaps.getOrDefault(original, original);
    }

    private static void register(GaugeTier tier, String folder) {
        SWAPS.put(tier, Map.of(
            AllPartialModels.FACTORY_PANEL, partial(folder, "panel"),
            AllPartialModels.FACTORY_PANEL_WITH_BULB, partial(folder, "panel_with_bulb"),
            AllPartialModels.FACTORY_PANEL_RESTOCKER, partial(folder, "panel_restocker"),
            AllPartialModels.FACTORY_PANEL_RESTOCKER_WITH_BULB, partial(folder, "panel_restocker_with_bulb")));
    }

    private static PartialModel partial(String folder, String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + folder + "/" + name));
    }

    private GaugeTierPartials() {}
}
