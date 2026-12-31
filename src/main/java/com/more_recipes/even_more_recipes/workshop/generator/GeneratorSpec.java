package com.more_recipes.even_more_recipes.workshop.generator;

import com.more_recipes.even_more_recipes.pyro.PyroFuels;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a table generator burns and gives ({@code tools/tables/generators_table.py}). It runs on items, a fluid, or the heat of the
 * block below; a redstone signal stops it.
 */
public record GeneratorSpec(int rpm, double capacity, List<ItemFuel> items, int anyFuelDivisor, List<FluidFuel> fluids, int tank,
                            Source source, @Nullable FluidFuel exhaust, @Nullable Ash ash) {

    /** What turns it without fuel. */
    public enum Source { NONE, HEAT, WIND, WATER, SUBMERGED }

    /** An item left over in {@code chance} of the item units it burns. */
    public record Ash(String item, float chance) {}

    public static final int EXHAUST_TANK = 4000;

    /** The Compressed generator: this many times the stress capacity, fuel use and tank. */
    public static final int COMPRESSED_FACTOR = 4;
    /** A superheated heat engine turns this much faster. */
    public static final int SUPERHEATED_FACTOR = 2;

    /** {@code match}: an item id or a {@code #tag}; {@code ticks} one item lasts. */
    public record ItemFuel(String match, int ticks) {}

    /** {@code match}: a fluid id or a {@code #tag}; {@code mbPerSecond} it burns. */
    public record FluidFuel(String match, int mbPerSecond) {}

    public static GeneratorSpec of(int rpm, double capacity) {
        return new GeneratorSpec(rpm, capacity, List.of(), 0, List.of(), 0, Source.NONE, null, null);
    }

    public GeneratorSpec burnsItem(String match, int ticks) {
        return new GeneratorSpec(rpm, capacity, add(items, new ItemFuel(match, ticks)), anyFuelDivisor, fluids, tank, source, exhaust, ash);
    }

    /** Every furnace fuel, for its burn time divided by {@code divisor}. */
    public GeneratorSpec burnsAnyFuel(int divisor) {
        return new GeneratorSpec(rpm, capacity, items, divisor, fluids, tank, source, exhaust, ash);
    }

    public GeneratorSpec burnsFluid(String match, int mbPerSecond) {
        return new GeneratorSpec(rpm, capacity, items, anyFuelDivisor, add(fluids, new FluidFuel(match, mbPerSecond)), Math.max(tank, 4000), source, exhaust, ash);
    }

    public GeneratorSpec withTank(int mb) {
        return new GeneratorSpec(rpm, capacity, items, anyFuelDivisor, fluids, mb, source, exhaust, ash);
    }

    /** Runs while the block below is heated, twice as fast when superheated. */
    public GeneratorSpec runsOnHeat() {
        return from(Source.HEAT);
    }

    /** Turns with the wind: needs open sky, faster high up and in rain (as the Anemometer measures it). */
    public GeneratorSpec runsOnWind() {
        return from(Source.WIND);
    }

    /** Turns with the water below: flowing water full speed, still water half. */
    public GeneratorSpec runsOnWater() {
        return from(Source.WATER);
    }

    /** Turns only under water: full speed in flowing water, oceans and rivers, else half. */
    public GeneratorSpec runsSubmerged() {
        return from(Source.SUBMERGED);
    }

    private GeneratorSpec from(Source source) {
        return new GeneratorSpec(rpm, capacity, items, anyFuelDivisor, fluids, tank, source, exhaust, ash);
    }

    /** Gives a fluid while it burns; with its {@link #EXHAUST_TANK} full it stops until somebody pipes it off. */
    public GeneratorSpec givesExhaust(String fluid, int mbPerSecond) {
        return new GeneratorSpec(rpm, capacity, items, anyFuelDivisor, fluids, tank, source, new FluidFuel(fluid, mbPerSecond), ash);
    }

    /** Leaves an item after some of its item fuel; with that slot full it stops. */
    public GeneratorSpec leavesAsh(String item, float chance) {
        return new GeneratorSpec(rpm, capacity, items, anyFuelDivisor, fluids, tank, source, exhaust, new Ash(item, chance));
    }

    public boolean heat() {
        return source == Source.HEAT;
    }

    public boolean takesItems() {
        return !items.isEmpty() || anyFuelDivisor > 0;
    }

    /** Ticks one item of the stack lasts, 0 when it is no fuel. */
    public int itemTicks(ItemStack stack) {
        if (stack.isEmpty() || stack.hasCraftingRemainingItem())
            return 0;
        for (ItemFuel fuel : items)
            if (fuel.match.startsWith("#") ? stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(fuel.match.substring(1))))
                : BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(fuel.match)))
                return fuel.ticks;
        return anyFuelDivisor > 0 ? PyroFuels.burnTime(stack) / anyFuelDivisor : 0;
    }

    /** mB per second of this fluid, 0 when it is no fuel. */
    public int fluidUse(FluidStack stack) {
        if (stack.isEmpty())
            return 0;
        for (FluidFuel fuel : fluids)
            if (fuel.match.startsWith("#") ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(fuel.match.substring(1))))
                : BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(ResourceLocation.parse(fuel.match)))
                return fuel.mbPerSecond;
        return 0;
    }

    private static <T> List<T> add(List<T> list, T value) {
        List<T> out = new ArrayList<>(list);
        out.add(value);
        return List.copyOf(out);
    }
}
