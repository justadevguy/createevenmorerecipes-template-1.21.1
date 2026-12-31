package com.more_recipes.even_more_recipes.compressed_spout.client;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Compressed-copper versions of the spout's three moving nozzle parts, swapped in by SpoutRendererMixin. */
public final class CompressedSpoutPartials {

    public static final PartialModel TOP = partial("top");
    public static final PartialModel MIDDLE = partial("middle");
    public static final PartialModel BOTTOM = partial("bottom");

    /** The Supercompressed Spout's titanium nozzle parts. */
    public static final PartialModel SUPER_TOP = partial("supercompressed_spout", "top");
    public static final PartialModel SUPER_MIDDLE = partial("supercompressed_spout", "middle");
    public static final PartialModel SUPER_BOTTOM = partial("supercompressed_spout", "bottom");

    private static final Map<PartialModel, PartialModel> SUPER_SWAPS = Map.of(
        AllPartialModels.SPOUT_TOP, SUPER_TOP,
        AllPartialModels.SPOUT_MIDDLE, SUPER_MIDDLE,
        AllPartialModels.SPOUT_BOTTOM, SUPER_BOTTOM);

    private static final Map<PartialModel, PartialModel> SWAPS = Map.of(
        AllPartialModels.SPOUT_TOP, TOP,
        AllPartialModels.SPOUT_MIDDLE, MIDDLE,
        AllPartialModels.SPOUT_BOTTOM, BOTTOM);

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    /** The nozzle part of the Supercompressed Spout. */
    public static PartialModel swapSuper(PartialModel original) {
        return SUPER_SWAPS.getOrDefault(original, original);
    }

    private static PartialModel partial(String name) {
        return partial("compressed_spout", name);
    }

    private static PartialModel partial(String dir, String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + dir + "/" + name));
    }

    private CompressedSpoutPartials() {}
}
