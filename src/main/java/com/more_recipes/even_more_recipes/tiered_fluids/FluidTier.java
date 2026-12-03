package com.more_recipes.even_more_recipes.tiered_fluids;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Our versions of Create's fluid blocks (tank, steam engine, pipes, pump, smart pipe, valve). Create's own
 * copper blocks have no tier (null). Each tier is its own pipe network (see TieredFluidBlock), its tanks only
 * merge with each other, and its engines only run on its own tanks.
 *
 * Iron is only a different material: it has Create's numbers. The compressed tiers have the compressed numbers.
 */
public enum FluidTier implements StringRepresentable {
    IRON("iron_", true, false),
    COMPRESSED("compressed_", false, true),
    COMPRESSED_IRON("compressed_iron_", true, true);

    public static final Codec<FluidTier> CODEC = StringRepresentable.fromEnum(FluidTier::values);

    /** Tank storage per block, compared to Create's tank. */
    public static final int COMPRESSED_TANK_CAPACITY = 10;
    /** Water a compressed boiler needs per level, compared to Create's boiler (10 mB/t becomes 100 mB/t). */
    public static final int COMPRESSED_BOILER_WATER = 10;
    /** Steam engine stress capacity, compared to Create's engine. */
    public static final double COMPRESSED_ENGINE_CAPACITY = 5;
    /** Pump pressure (and so flow rate), compared to Create's pump: 1280 mB/t at 256 RPM. */
    public static final float COMPRESSED_PUMP_PRESSURE = 10;
    /** Pump stress per RPM, compared to Create's pump. */
    public static final double COMPRESSED_PUMP_STRESS = 8;

    /** Prefix of every registry id and asset folder of this tier, e.g. "compressed_" in compressed_fluid_tank. */
    public final String prefix;
    public final boolean iron;
    public final boolean compressed;

    FluidTier(String prefix, boolean iron, boolean compressed) {
        this.prefix = prefix;
        this.iron = iron;
        this.compressed = compressed;
    }

    /** Registry id of this tier's version of a block, e.g. id("fluid_tank") = "iron_fluid_tank". */
    public String id(String base) {
        return prefix + base;
    }

    public int tankCapacityMultiplier() {
        return compressed ? COMPRESSED_TANK_CAPACITY : 1;
    }

    public int boilerWaterMultiplier() {
        return compressed ? COMPRESSED_BOILER_WATER : 1;
    }

    public double engineCapacityMultiplier() {
        return compressed ? COMPRESSED_ENGINE_CAPACITY : 1;
    }

    public float pumpPressureMultiplier() {
        return compressed ? COMPRESSED_PUMP_PRESSURE : 1;
    }

    public double pumpStressMultiplier() {
        return compressed ? COMPRESSED_PUMP_STRESS : 1;
    }

    /** Tank capacity per block for this tier, from Create's configured capacity (8 buckets by default). */
    public int scaleTankCapacity(int createCapacity) {
        return (int) Math.min((long) createCapacity * tankCapacityMultiplier(), Integer.MAX_VALUE);
    }

    /** The tier of one of our fluid blocks, or null for anything else (including Create's own blocks). */
    public static @Nullable FluidTier of(BlockState state) {
        return state.getBlock() instanceof TieredFluidBlock block ? block.tier() : null;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
