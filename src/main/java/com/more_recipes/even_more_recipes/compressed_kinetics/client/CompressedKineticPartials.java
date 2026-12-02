package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Recoloured moving parts of the compressed kinetic machines (Create's renderers draw its own). */
public final class CompressedKineticPartials {

    public static final PartialModel MILLSTONE_COG = partial("compressed_millstone/inner");
    public static final PartialModel PRESS_HEAD = partial("compressed_mechanical_press/head");
    public static final PartialModel MIXER_HEAD = partial("compressed_mechanical_mixer/head");
    public static final PartialModel MIXER_POLE = partial("compressed_mechanical_mixer/pole");
    public static final PartialModel CRUSHING_WHEEL = partial("compressed_crushing_wheel/block");
    /** Template for the spinning wheel; its oak planks/logs are swapped for the wheel's material at render time. */
    public static final PartialModel WATER_WHEEL = partial("compressed_water_wheel/wheel");

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    private CompressedKineticPartials() {}
}
