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
    // Internal
    public static final BuffGrade COOLDOWN = add("cooldown", BuffChannel.COOLDOWN, 1, 0, 0, 0);
    public static final BuffGrade GOVERNOR = add("governor", BuffChannel.GOVERNOR, 1, 0, 0, 1.0f);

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
