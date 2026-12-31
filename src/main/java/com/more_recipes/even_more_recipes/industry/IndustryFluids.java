package com.more_recipes.even_more_recipes.industry;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

/**
 * The Industry update's fluids. Like the Workshop's and the ore line's they have no block or bucket (they live in
 * tanks, pipes, basins and Fluid Canisters) and are drawn with the shared slurry textures in their own tint
 * ({@code IndustryClient}). Lang: {@code fluid_type.createevenmorerecipes.<id>}. The machines that make and use them
 * come in later stages.
 */
public final class IndustryFluids {

    /** Coolant: the Heat Exchanger and Cryo Chiller's working fluid. Icy cyan. */
    public static final OreProcessing.Slurry COOLANT = OreProcessing.slurry("coolant", 0xFF5CE0F0, false);
    /** Distilled Water: boiled and condensed clean. Very pale blue, nearly clear. */
    public static final OreProcessing.Slurry DISTILLED_WATER = OreProcessing.slurry("distilled_water", 0xFFE3F0FA, false);
    /** Tar: the heavy fraction of distilling Creosote. Near-black brown, darker than Creosote. */
    public static final OreProcessing.Slurry TAR = OreProcessing.slurry("tar", 0xFF140D08, false);
    /** Naphtha: a light fraction from the Distillation Column. Amber-yellow. */
    public static final OreProcessing.Slurry NAPHTHA = OreProcessing.slurry("naphtha", 0xFFF2B233, false);
    /** Ethanol: distilled from fermented plant matter. Pale, faintly yellow. */
    public static final OreProcessing.Slurry ETHANOL = OreProcessing.slurry("ethanol", 0xFFF3EEC4, false);

    /** Fuel Oil: the heavy fuel fraction of the Distillation update. Dark brown. */
    public static final OreProcessing.Slurry FUEL_OIL = OreProcessing.slurry("fuel_oil", 0xFF3B2414, false);
    /** Kerosene: a clean, strong liquid fuel. Pale blue-white. */
    public static final OreProcessing.Slurry KEROSENE = OreProcessing.slurry("kerosene", 0xFFD8EEF2, false);
    /** Fuel Gas: the lightest fraction, burnt as a gas. Pale lavender grey. */
    public static final OreProcessing.Slurry FUEL_GAS = OreProcessing.slurry("fuel_gas", 0xFFB9B3D6, false);
    /** Glycerin: a byproduct that makes Coolant with Distilled Water. Cream. */
    public static final OreProcessing.Slurry GLYCERIN = OreProcessing.slurry("glycerin", 0xFFF4F0DC, false);

    /** Black Liquor: the spent cooking liquor of the Paper Mill Line; the Recovery Boiler burns it back to chemicals. Dark olive. */
    public static final OreProcessing.Slurry BLACK_LIQUOR = OreProcessing.slurry("black_liquor", 0xFF2A2412, false);

    private IndustryFluids() {}

    public static List<OreProcessing.Slurry> all() {
        return List.of(COOLANT, DISTILLED_WATER, TAR, NAPHTHA, ETHANOL, FUEL_OIL, KEROSENE, FUEL_GAS, GLYCERIN, BLACK_LIQUOR);
    }

    /** Loading the class registers the fluids (on OreProcessing's registers, which the mod constructor binds). */
    static void init() {}
}
