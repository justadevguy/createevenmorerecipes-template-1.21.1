package com.more_recipes.even_more_recipes.netkit;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.fluids.FluidStack;

/** A network of conduits and ports: what it carries, how much and how far. */
public record NetSpec(Carries carries, int rate, int reach, String only) {

    public enum Carries {
        ITEMS, FLUID, REDSTONE
    }

    public NetSpec(Carries carries, int rate, int reach) {
        this(carries, rate, reach, "");
    }

    /** Whether this network carries the fluid: everything, unless it is held to a tag. */
    public boolean accepts(FluidStack fluid) {
        return only.isEmpty() || fluid.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(only)));
    }
}
