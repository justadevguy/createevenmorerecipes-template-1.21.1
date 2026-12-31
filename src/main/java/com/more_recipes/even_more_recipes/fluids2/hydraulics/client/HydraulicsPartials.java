package com.more_recipes.even_more_recipes.fluids2.hydraulics.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** The moving heads of the Hydrostatic Presses (created while the client mod is constructed, before models load). */
public final class HydraulicsPartials {

    public static final PartialModel PRESS_HEAD = partial("hydrostatic_press/head");
    public static final PartialModel COMPRESSED_PRESS_HEAD = partial("compressed_hydrostatic_press/head");
    public static final PartialModel SUPER_PRESS_HEAD = partial("supercompressed_hydrostatic_press/head");

    /** The head of a press with this speed multiplier (3 plain, 6 Compressed, 9 Supercompressed). */
    public static PartialModel pressHead(int multiplier) {
        return multiplier > 6 ? SUPER_PRESS_HEAD : multiplier > 3 ? COMPRESSED_PRESS_HEAD : PRESS_HEAD;
    }

    private HydraulicsPartials() {}

    /** Loading the class creates the partials. */
    public static void init() {}

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }
}
