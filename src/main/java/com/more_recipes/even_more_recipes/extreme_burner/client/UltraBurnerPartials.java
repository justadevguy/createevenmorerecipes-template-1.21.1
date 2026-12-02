package com.more_recipes.even_more_recipes.extreme_burner.client;

import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllPartialModels;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SpriteShifter;
import net.minecraft.resources.ResourceLocation;

/**
 * Purple versions of the superheated blaze head, rods and flame, used when an Extreme Blaze Burner is Ultra-heated.
 * Create's renderer and Flywheel visual are reused; mixins swap these in.
 */
public final class UltraBurnerPartials {

    public static final PartialModel BLAZE = partial("blaze/ultra");
    public static final PartialModel BLAZE_ACTIVE = partial("blaze/ultra_active");
    public static final PartialModel RODS_SMALL = partial("ultra_rods_small");
    public static final PartialModel RODS_LARGE = partial("ultra_rods_large");

    /** Scrolling purple flame (Create scrolls a flame texture over its flame model). */
    public static final SpriteShiftEntry FLAME = SpriteShifter.get(
        ResourceLocation.fromNamespaceAndPath("create", "block/blaze_burner_flame"),
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/extreme_blaze_burner/flame_ultra_scroll"));

    private static final Map<PartialModel, PartialModel> SWAPS = Map.of(
        AllPartialModels.BLAZE_SUPER, BLAZE,
        AllPartialModels.BLAZE_SUPER_ACTIVE, BLAZE_ACTIVE,
        AllPartialModels.BLAZE_BURNER_SUPER_RODS, RODS_SMALL,
        AllPartialModels.BLAZE_BURNER_SUPER_RODS_2, RODS_LARGE);

    /** Must run during client mod construction, before models and textures load. */
    public static void init() {}

    /** The Ultra version of one of Create's superheated burner parts (or the same part if there is none). */
    public static PartialModel swap(PartialModel original) {
        return SWAPS.getOrDefault(original, original);
    }

    private static PartialModel partial(String name) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/extreme_blaze_burner/" + name));
    }

    private UltraBurnerPartials() {}
}
