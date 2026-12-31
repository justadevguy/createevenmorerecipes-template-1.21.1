package com.more_recipes.even_more_recipes.fluids;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * One Fluid Expansion fluid: id, ARGB tint, {@link Kind}, {@link Flag}s, viscosity divisor (how much slower
 * machines move it, see {@code FluidHazards}) and its registered type, source and flowing fluid. {@code bucket} is
 * null for gases, {@code block} is null unless the fluid is placeable.
 */
public record ExpansionFluid(String id, int tint, Kind kind, Set<Flag> flags, int viscosityDiv,
                             DeferredHolder<FluidType, FluidType> type,
                             DeferredHolder<Fluid, BaseFlowingFluid.Source> source,
                             DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing,
                             @Nullable DeferredItem<Item> bucket,
                             @Nullable DeferredBlock<Block> block) {

    /** Physical family: sets density, viscosity, temperature and the textures. */
    public enum Kind { WATERY, OILY, GAS, MOLTEN, CRYO }

    public enum Flag { PLACEABLE, FLAMMABLE, CORROSIVE_1, CORROSIVE_2, TOXIC, HOT, CORROSIVE_3 }

    public boolean has(Flag flag) {
        return flags.contains(flag);
    }

    public boolean isGas() {
        return kind == Kind.GAS;
    }

    public boolean placeable() {
        return flags.contains(Flag.PLACEABLE);
    }
}
