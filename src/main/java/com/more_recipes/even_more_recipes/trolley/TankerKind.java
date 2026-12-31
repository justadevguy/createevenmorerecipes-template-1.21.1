package com.more_recipes.even_more_recipes.trolley;

import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;

import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The three Tanker Trolleys and the container rules of their tank, taken from the Fluid Expansion tiers: a tank refuses a
 * fluid more corrosive than its material resists ({@link FluidTier.Material#corrosionResistance}: Bronze none, Steel and
 * Titanium strong acids, never a superacid), a gas when the material is below grade 2, and a fluid hotter than the
 * material melts at. Only the Insulated Tanker takes hot (1000 K and up) and cryogenic (below 150 K) fluids; the other two
 * refuse them, like a pipe or tank that is not made for them.
 */
public enum TankerKind {
    TANKER(Trolleys.TANKER_CAPACITY, FluidTier.Material.BRONZE, false),
    COMPRESSED(Trolleys.COMPRESSED_TANKER_CAPACITY, FluidTier.Material.TITANIUM, false),
    INSULATED(Trolleys.INSULATED_TANKER_CAPACITY, FluidTier.Material.STEEL, true);

    public final int capacity;
    public final FluidTier.Material material;
    public final boolean insulated;

    TankerKind(int capacity, FluidTier.Material material, boolean insulated) {
        this.capacity = capacity;
        this.material = material;
        this.insulated = insulated;
    }

    /** Why the tank refuses {@code fluid} ("corrosive", "gas", "melts", "hot" or "cold"), or null when it holds it. */
    public String refusal(FluidStack fluid) {
        if (fluid.isEmpty())
            return null;
        if (FluidHazards.corrosionLevel(fluid) > material.corrosionResistance)
            return "corrosive";
        if (FluidHazards.isGas(fluid) && material.grade < 2)
            return "gas";
        int temperature = fluid.getFluidType().getTemperature(fluid);
        if (temperature > material.maxFluidTemperature)
            return "melts";
        if (!insulated && FluidHazards.isHot(fluid))
            return "hot";
        if (!insulated && FluidHazards.isCryogenic(fluid))
            return "cold";
        return null;
    }

    public boolean allows(FluidStack fluid) {
        return refusal(fluid) == null;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
