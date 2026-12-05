package com.more_recipes.even_more_recipes.kinetic.combustion;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Combustion Engine's fluid fuels: burn ticks (furnace time) per mB, before the engine's 1/4, and whether the fuel
 * is blaze fuel ({@value CombustionEngineBlockEntity#BLAZE_RPM} RPM instead of
 * {@value CombustionEngineBlockEntity#NORMAL_RPM}). Built in: lava (20, normal) and Molten Blaze (24, blaze). Other
 * holders add theirs from {@code commonSetup} (the Industry update adds Ethanol and Naphtha).
 */
public final class CombustionFluidFuel {

    /** {@code burnPerMb} furnace ticks per mB; blaze fuel spins the engine at blaze RPM. */
    public record Fuel(int burnPerMb, boolean blaze) {}

    private static final Map<Supplier<? extends Fluid>, Fuel> FUELS = new LinkedHashMap<>();

    static {
        register(() -> Fluids.LAVA, CombustionEngineBlockEntity.LAVA_BURN_PER_MB, false);
        register(Blazesteel.MOLTEN_BLAZE.source(), CombustionEngineBlockEntity.BLAZE_BURN_PER_MB, true);
    }

    private CombustionFluidFuel() {}

    public static synchronized void register(Supplier<? extends Fluid> fluid, int burnPerMb, boolean blaze) {
        if (burnPerMb <= 0)
            throw new IllegalArgumentException("Bad combustion fuel");
        FUELS.put(fluid, new Fuel(burnPerMb, blaze));
    }

    /** The fuel entry for this fluid, or null if the engine can't burn it. */
    public static @Nullable Fuel fuelFor(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        for (Map.Entry<Supplier<? extends Fluid>, Fuel> entry : FUELS.entrySet())
            if (stack.getFluid().isSame(entry.getKey().get()))
                return entry.getValue();
        return null;
    }

    /** Every fuel (JEI and tooltips). */
    public static Map<Supplier<? extends Fluid>, Fuel> all() {
        return FUELS;
    }
}
