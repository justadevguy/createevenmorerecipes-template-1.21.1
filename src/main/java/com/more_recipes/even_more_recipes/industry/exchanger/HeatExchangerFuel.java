package com.more_recipes.even_more_recipes.industry.exchanger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Heat Exchanger's fuel table. Each entry says which fluid it is, the heat it gives ({@link HeatLevel#KINDLED} =
 * Heated, {@link HeatLevel#SEETHING} = Superheated), how many mB are drained per
 * {@link HeatExchangerBlockEntity#DRAIN_INTERVAL} ticks of work, and optionally a byproduct item left per
 * {@code perByproduct} mB burnt. Built in: lava (the {@code minecraft:lava} fluid tag) and Molten Blaze;
 * {@code IndustryFuels.commonSetup} adds the Distillation fuels. Everything the exchanger does with a fuel (the
 * blockstate, light, particles, boiler heat, which recipes it can serve, goggles, the Display Source and the tank's
 * validator) reads it from here. Ultra heat is never served.
 *
 * @param id stable id: the key of the entry's burnt-mB counter in the block entity's saved data
 */
public record HeatExchangerFuel(String id, Predicate<FluidStack> matches, HeatLevel heat, int drain,
                                @Nullable Supplier<? extends Item> byproduct, int perByproduct) {

    private static final List<HeatExchangerFuel> FUELS = new ArrayList<>();

    static {
        register("lava", fluid -> fluid.is(FluidTags.LAVA), HeatLevel.KINDLED, 25, () -> Items.OBSIDIAN, 1000);
        register("molten_blaze", of(Blazesteel.MOLTEN_BLAZE.source()), HeatLevel.SEETHING, 10, Blazesteel.CINDER_DUST, 1000);
    }

    /** A fuel with a byproduct item per {@code perByproduct} mB burnt. {@code heat} is KINDLED or SEETHING. */
    public static synchronized void register(String id, Predicate<FluidStack> matches, HeatLevel heat, int drain,
                                             @Nullable Supplier<? extends Item> byproduct, int perByproduct) {
        if (drain <= 0 || (heat != HeatLevel.KINDLED && heat != HeatLevel.SEETHING) || (byproduct != null && perByproduct <= 0))
            throw new IllegalArgumentException("Bad heat exchanger fuel " + id);
        FUELS.add(new HeatExchangerFuel(id, matches, heat, drain, byproduct, perByproduct));
    }

    /** A fuel without a byproduct. */
    public static void register(String id, Predicate<FluidStack> matches, HeatLevel heat, int drain) {
        register(id, matches, heat, drain, null, 0);
    }

    /** A predicate matching one fluid. */
    public static Predicate<FluidStack> of(Supplier<? extends Fluid> fluid) {
        return stack -> stack.getFluid().isSame(fluid.get());
    }

    /** The entry for this fluid, or null if the exchanger can't burn it. */
    public static @Nullable HeatExchangerFuel find(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        for (HeatExchangerFuel fuel : FUELS)
            if (fuel.matches.test(stack))
                return fuel;
        return null;
    }

    public static boolean isFuel(FluidStack stack) {
        return find(stack) != null;
    }

    /** The heat this fluid gives; NONE for an empty tank or a non-fuel. */
    public static HeatLevel heatOf(FluidStack stack) {
        HeatExchangerFuel fuel = find(stack);
        return fuel == null ? HeatLevel.NONE : fuel.heat;
    }

    /** Every entry (JEI and tooltips). */
    public static List<HeatExchangerFuel> all() {
        return FUELS;
    }

    /** Whether this heat satisfies a recipe's demand: Heated is served by either, Superheated only by SEETHING. */
    public boolean serves(HeatCondition demand) {
        return demand == HeatCondition.HEATED
            || (heat == HeatLevel.SEETHING && demand == HeatCondition.SUPERHEATED);
    }
}
