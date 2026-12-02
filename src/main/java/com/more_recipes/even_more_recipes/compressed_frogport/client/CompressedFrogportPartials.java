package com.more_recipes.even_more_recipes.compressed_frogport.client;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Recoloured frogport body, head and tongue, swapped in by FrogportRendererMixin / FrogportVisualMixin. */
public final class CompressedFrogportPartials {

    public static final PartialModel BODY = partial("body");
    public static final PartialModel HEAD = partial("head");
    public static final PartialModel HEAD_GOGGLES = partial("head_goggles");
    public static final PartialModel TONGUE = partial("tongue");

    private static final Map<PartialModel, PartialModel> SWAPS = Map.of(
        AllPartialModels.FROGPORT_BODY, BODY,
        AllPartialModels.FROGPORT_HEAD, HEAD,
        AllPartialModels.FROGPORT_HEAD_GOGGLES, HEAD_GOGGLES,
        AllPartialModels.FROGPORT_TONGUE, TONGUE);

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/compressed_frogport/" + name));
    }

    private CompressedFrogportPartials() {}
}
