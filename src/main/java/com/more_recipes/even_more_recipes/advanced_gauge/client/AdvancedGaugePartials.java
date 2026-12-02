package com.more_recipes.even_more_recipes.advanced_gauge.client;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Purple versions of the gauge panel models, swapped in for advanced panels by FactoryPanelModelMixin. */
public final class AdvancedGaugePartials {

    private static final Map<PartialModel, PartialModel> SWAPS = Map.of(
        AllPartialModels.FACTORY_PANEL, partial("panel"),
        AllPartialModels.FACTORY_PANEL_WITH_BULB, partial("panel_with_bulb"),
        AllPartialModels.FACTORY_PANEL_RESTOCKER, partial("panel_restocker"),
        AllPartialModels.FACTORY_PANEL_RESTOCKER_WITH_BULB, partial("panel_restocker_with_bulb"));

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/advanced_factory_gauge/" + name));
    }

    private AdvancedGaugePartials() {}
}
