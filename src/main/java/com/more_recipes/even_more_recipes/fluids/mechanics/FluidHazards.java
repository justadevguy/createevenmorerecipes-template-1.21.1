package com.more_recipes.even_more_recipes.fluids.mechanics;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid.Flag;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** Static fluid properties used by machines: no world access, read from the Fluid Expansion flags. */
public final class FluidHazards {
    private FluidHazards() {}

    /** The Fluid Expansion entry of a fluid (source or flowing), or null for any other fluid. */
    public static ExpansionFluid expansion(Fluid fluid) {
        ResourceLocation key = BuiltInRegistries.FLUID.getKey(fluid);
        if (!key.getNamespace().equals(CreateEvenMoreRecipes.MODID)) return null;
        String path = key.getPath();
        return ExpansionFluids.byId(path.startsWith("flowing_") ? path.substring(8) : path);
    }

    public static boolean isCorrosive(FluidStack stack) {
        return corrosionLevel(stack) > 0;
    }

    /** Corrosion level of superacids (Fluid Expansion III): only PTFE pipes and tanks resist it. */
    public static final int SUPERACID = 3;

    /** 0 not corrosive, 1 mild, 2 strong, 3 superacid. */
    public static int corrosionLevel(FluidStack stack) {
        ExpansionFluid f = expansion(stack.getFluid());
        if (f == null) return 0;
        return f.has(Flag.CORROSIVE_3) ? SUPERACID : f.has(Flag.CORROSIVE_2) ? 2 : f.has(Flag.CORROSIVE_1) ? 1 : 0;
    }

    public static boolean isSuperacid(FluidStack stack) {
        return corrosionLevel(stack) >= SUPERACID;
    }

    /** How many times slower machines move this fluid (1 = normal). */
    public static int viscosityDivisor(FluidStack stack) {
        Fluid fluid = stack.getFluid();
        if (fluid == IndustryFluids.TAR.source().get() || fluid == IndustryFluids.TAR.flowing().get()) return 4;
        ExpansionFluid f = expansion(fluid);
        return f == null ? 1 : f.viscosityDiv();
    }

    public static boolean isGas(FluidStack stack) {
        return stack.getFluidType().isLighterThanAir();
    }

    public static boolean isHot(FluidStack stack) {
        return stack.getFluidType().getTemperature(stack) >= 1000;
    }

    public static boolean isToxic(FluidStack stack) {
        ExpansionFluid f = expansion(stack.getFluid());
        return f != null && f.has(Flag.TOXIC);
    }

    public static boolean isCryogenic(FluidStack stack) {
        return stack.getFluidType().getTemperature(stack) < 150;
    }
}
