package com.more_recipes.even_more_recipes.maintenance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.material.Fluid;

/**
 * Every grade of every Maintenance channel, in one table so JEI, lang and Ponder read the same numbers. Items are tied
 * to their grade by {@link BuffItem}; fluids by {@link #registerFluid} (in common setup).
 */
public final class BuffGrades {

    private static final Map<String, BuffGrade> BY_ID = new HashMap<>();
    private static final List<BuffGrade> ALL = new ArrayList<>();
    private static final Map<Fluid, BuffGrade> BY_FLUID = new IdentityHashMap<>();

    // Cooling (speed)
    public static final BuffGrade ICE_PACK = add("ice_pack", BuffChannel.COOLING, 1.1f, 6_000, 0, 0);
    public static final BuffGrade WATER_COOLING = add("water_cooling", BuffChannel.COOLING, 1.1f, 0, 10, 0);
    public static final BuffGrade PACKED_ICE_PACK = add("packed_ice_pack", BuffChannel.COOLING, 1.2f, 12_000, 0, 0);
    public static final BuffGrade COOLANT = add("coolant", BuffChannel.COOLING, 1.3f, 0, 20, 0);
    public static final BuffGrade BLUE_ICE_PACK = add("blue_ice_pack", BuffChannel.COOLING, 1.3f, 24_000, 0, 0);
    public static final BuffGrade CHILLED_BRINE = add("chilled_brine", BuffChannel.COOLING, 1.4f, 0, 24, 0);
    public static final BuffGrade CRYO_COOLANT = add("cryo_coolant", BuffChannel.COOLING, 1.5f, 0, 30, 0.5f);
    public static final BuffGrade LIQUID_NITROGEN = add("liquid_nitrogen", BuffChannel.COOLING, 1.5f, 0, 60, 0.5f);
    // Damping (stress; generators 2 - value capacity)
    public static final BuffGrade FELT_PAD = add("felt_pad", BuffChannel.DAMPING, 0.9f, 24_000, 0, 0);
    public static final BuffGrade CORK_MOUNT = add("cork_mount", BuffChannel.DAMPING, 0.8f, 36_000, 0, 0);
    public static final BuffGrade SPRING_MOUNT = add("spring_mount", BuffChannel.DAMPING, 0.7f, 48_000, 0, 0);
    public static final BuffGrade RUBBER_ISOLATOR = add("rubber_isolator", BuffChannel.DAMPING, 0.6f, 60_000, 0, 0);
    // Cutting Fluid (wear)
    public static final BuffGrade SOLUBLE_OIL = add("soluble_oil", BuffChannel.CUTTING, 0.75f, 0, 20, 0);
    public static final BuffGrade SULFURIZED_CUTTING_OIL = add("sulfurized_cutting_oil", BuffChannel.CUTTING, 0.5f, 0, 40, 0);
    public static final BuffGrade SYNTHETIC_CUTTING_FLUID = add("synthetic_cutting_fluid", BuffChannel.CUTTING, 0.25f, 0, 60, 0);
    // Fuel Economy (burn time)
    public static final BuffGrade FUEL_STABILIZER = add("fuel_stabilizer", BuffChannel.FUEL, 1.25f, 12_000, 0, 0);
    public static final BuffGrade COMBUSTION_CATALYST = add("combustion_catalyst", BuffChannel.FUEL, 1.5f, 24_000, 0, 0);
    public static final BuffGrade OXYGEN = add("oxygen", BuffChannel.FUEL, 1.5f, 0, 10, 0);
    public static final BuffGrade BLAZING_ADDITIVE = add("blazing_additive", BuffChannel.FUEL, 2.0f, 48_000, 0, 0);
    public static final BuffGrade LIQUID_OXYGEN = add("liquid_oxygen", BuffChannel.FUEL, 2.0f, 0, 30, 0);
    // Overdrive (burst)
    public static final BuffGrade OVERDRIVE_CHARGE = add("overdrive_charge", BuffChannel.OVERDRIVE, 2.0f, 600, 0, 0);
    public static final BuffGrade SUPERCHARGED_OVERDRIVE_CHARGE = add("supercharged_overdrive_charge", BuffChannel.OVERDRIVE, 2.0f, 1_200, 0, 0);
    // Byproduct Recovery (chance)
    public static final BuffGrade SORTING_REAGENT = add("sorting_reagent", BuffChannel.BYPRODUCT, 1.1f, 12_000, 0, 0);
    public static final BuffGrade REFINING_REAGENT = add("refining_reagent", BuffChannel.BYPRODUCT, 1.25f, 24_000, 0, 0);
    public static final BuffGrade ZEOLITE_REAGENT = add("zeolite_reagent", BuffChannel.BYPRODUCT, 1.35f, 30_000, 0, 0);
    public static final BuffGrade PRISMATIC_REAGENT = add("prismatic_reagent", BuffChannel.BYPRODUCT, 1.5f, 36_000, 0, 0);
    // Fertile (Nature update: jobs per pass of the Crop Harvester / Planter, Tree Planter, Cane Cutter, Fertilizer Spreader)
    public static final BuffGrade NUTRIENT_PACK = add("nutrient_pack", BuffChannel.FERTILE, 1.25f, 12_000, 0, 0);
    public static final BuffGrade NITRATE_PACK = add("nitrate_pack", BuffChannel.FERTILE, 1.5f, 24_000, 0, 0);
    public static final BuffGrade LIQUID_FERTILIZER = add("liquid_fertilizer", BuffChannel.FERTILE, 1.5f, 0, 20, 0);
    public static final BuffGrade PHOSPHATE_PACK = add("phosphate_pack", BuffChannel.FERTILE, 1.75f, 36_000, 0, 0);
    public static final BuffGrade GUANO_PACK = add("guano_pack", BuffChannel.FERTILE, 2.0f, 48_000, 0, 0);
    // Hyper (Booster Fluids: speed x value, and the hard ceiling rises by capBonus; each also adds capBonus to the cap sum)
    public static final BuffGrade LIQUID_HELIUM = add("liquid_helium", BuffChannel.HYPER, 1.25f, 0, 40, 1.0f);
    public static final BuffGrade SUPERFLUID_COOLANT = add("superfluid_coolant", BuffChannel.HYPER, 1.5f, 0, 30, 2.0f);
    // Booster Fluids chat 2: Hydraulic Assist (stroke machines), Silicone Oil damping, Liquid Argon shielding, Catalysis
    public static final BuffGrade HYDRAULIC_FLUID = add("hydraulic_fluid", BuffChannel.ASSIST, 1.5f, 0, 30, 0);
    public static final BuffGrade SYNTHETIC_HYDRAULIC_FLUID = add("synthetic_hydraulic_fluid", BuffChannel.ASSIST, 2.0f, 0, 45, 0);
    public static final BuffGrade SILICONE_OIL = add("silicone_oil", BuffChannel.DAMPING, 0.5f, 0, 40, 0);
    public static final BuffGrade LIQUID_ARGON = add("liquid_argon", BuffChannel.CUTTING, 0.1f, 0, 90, 0);
    public static final BuffGrade HYDROGEN_PEROXIDE = add("hydrogen_peroxide", BuffChannel.CATALYSIS, 1.25f, 0, 30, 0);
    public static final BuffGrade FLUOROSULFURIC_ACID = add("fluorosulfuric_acid", BuffChannel.CATALYSIS, 1.5f, 0, 40, 0);
    // Booster Fluids chat 3: Ozone (Fuel Economy via the Oxygen Lance), Liquid Experience / Light (Fertile, one machine family
    // each), the Afterburner burst fluids (Overdrive: ticks = burst length, ticksPerMb sets the cost: 400 / 4 = 100 mB, 400 / 2 = 200 mB)
    public static final BuffGrade OZONE = add("ozone", BuffChannel.FUEL, 2.5f, 0, 20, 0);
    public static final BuffGrade LIQUID_LIGHT = add("liquid_light", BuffChannel.FERTILE, 1.75f, 0, 40, 0);
    public static final BuffGrade LIQUID_EXPERIENCE = add("liquid_experience", BuffChannel.FERTILE, 2.0f, 0, 40, 0);
    public static final BuffGrade ROCKET_KEROSENE = add("rocket_kerosene", BuffChannel.OVERDRIVE, 2.5f, 400, 4, 0);
    public static final BuffGrade HYPERGOLIC_FUEL = add("hypergolic_fuel", BuffChannel.OVERDRIVE, 3.0f, 400, 2, 0);
    // Internal
    public static final BuffGrade COOLDOWN = add("cooldown", BuffChannel.COOLDOWN, 1, 0, 0, 0);
    public static final BuffGrade GOVERNOR = add("governor", BuffChannel.GOVERNOR, 1, 0, 0, 1.0f);
    /** Booster Fluids chat 4: the Cryo Governor's grade (cap +1.5; value 1.5 only makes it outrank {@link #GOVERNOR}). */
    public static final BuffGrade CRYO_GOVERNOR = add("cryo_governor", BuffChannel.GOVERNOR, 1.5f, 0, 0, 1.5f);

    /** Overdrive cooldown after a burst: 2 min, halved when Cooling is active as the charge is applied. */
    public static final int OVERDRIVE_COOLDOWN = 2_400;

    private BuffGrades() {}

    private static BuffGrade add(String id, BuffChannel channel, float value, int ticks, int ticksPerMb, float capBonus) {
        BuffGrade grade = new BuffGrade(id, channel, value, ticks, ticksPerMb, capBonus);
        BY_ID.put(id, grade);
        ALL.add(grade);
        return grade;
    }

    public static @Nullable BuffGrade byId(String id) {
        return BY_ID.get(id);
    }

    /** Every grade (internal ones included), in table order. */
    public static List<BuffGrade> all() {
        return Collections.unmodifiableList(ALL);
    }

    /** Ties a fluid to a fluid grade (sources and flowing both). Call in common setup. */
    public static void registerFluid(Fluid fluid, BuffGrade grade) {
        BY_FLUID.put(fluid, grade);
    }

    public static @Nullable BuffGrade forFluid(Fluid fluid) {
        return BY_FLUID.get(fluid);
    }

    /**
     * Whether a Booster Injector takes {@code grade}'s fluid: every Hyper grade plus the top fluid grade of each older
     * channel (Cryo Coolant, Liquid Nitrogen, Synthetic Cutting Fluid, Liquid Oxygen), the signature fluids of chat 2
     * (both Hydraulic Assist grades, Silicone Oil, Liquid Argon, both Catalysis grades), chat 3's Ozone, Liquid Light and
     * Liquid Experience. The Afterburner fluids (Rocket Kerosene, Hypergolic Fuel) are not Injector fluids: only an
     * Afterburner takes them ({@link #isBurst}).
     */
    public static boolean isBooster(@Nullable BuffGrade grade) {
        return grade != null && (grade.channel() == BuffChannel.HYPER || BOOSTERS.contains(grade));
    }

    private static final java.util.Set<BuffGrade> BOOSTERS = java.util.Set.of(CRYO_COOLANT, LIQUID_NITROGEN,
        SYNTHETIC_CUTTING_FLUID, LIQUID_OXYGEN, HYDRAULIC_FLUID, SYNTHETIC_HYDRAULIC_FLUID, SILICONE_OIL, LIQUID_ARGON,
        HYDROGEN_PEROXIDE, FLUOROSULFURIC_ACID, OZONE, LIQUID_LIGHT, LIQUID_EXPERIENCE);

    /** A fluid Overdrive grade: a burst the Afterburner fires, never a continuous grant. */
    public static boolean isBurst(@Nullable BuffGrade grade) {
        return grade != null && grade.channel() == BuffChannel.OVERDRIVE && grade.isFluid();
    }

    /** The mB one burst of a fluid Overdrive grade costs a normal machine. */
    public static int burstCost(BuffGrade grade) {
        return (grade.ticks() + grade.ticksPerMb() - 1) / grade.ticksPerMb();
    }

    /** The fluids tied to {@code grade} (for JEI). */
    public static List<Fluid> fluidsOf(BuffGrade grade) {
        List<Fluid> fluids = new ArrayList<>();
        BY_FLUID.forEach((fluid, g) -> {
            if (g == grade)
                fluids.add(fluid);
        });
        return fluids;
    }
}
