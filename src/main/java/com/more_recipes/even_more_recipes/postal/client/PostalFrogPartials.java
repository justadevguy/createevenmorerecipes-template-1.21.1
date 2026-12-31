package com.more_recipes.even_more_recipes.postal.client;

import java.util.HashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.postal.frog.PostalFrogs;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/**
 * Recoloured frog body, head and goggled head (the tongue and base keep Create's {@code port2}) of every Postal frogport skin ({@code block/<skin>/<part>}, written by
 * {@code tools/postal/gen_postal_chat3.py}), swapped in by FrogportRendererMixin / FrogportVisualMixin.
 */
public final class PostalFrogPartials {

    private static final Map<String, Map<PartialModel, PartialModel>> SKINS = new HashMap<>();

    /** Must run during client mod construction, before models load. */
    public static void init() {
        for (String skin : PostalFrogs.SKINS)
            SKINS.put(skin, Map.of(
                AllPartialModels.FROGPORT_BODY, partial(skin, "body"),
                AllPartialModels.FROGPORT_HEAD, partial(skin, "head"),
                AllPartialModels.FROGPORT_HEAD_GOGGLES, partial(skin, "head_goggles")));
    }

    public static PartialModel swap(String skin, PartialModel original) {
        Map<PartialModel, PartialModel> swaps = SKINS.get(skin);
        return swaps == null ? original : swaps.getOrDefault(original, original);
    }

    private static PartialModel partial(String skin, String part) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + skin + "/" + part));
    }

    private PostalFrogPartials() {}
}
