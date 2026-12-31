package com.more_recipes.even_more_recipes.fluids3.power;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * The Hydro Turbine (a Pelton wheel): {@value #INTAKE} mB of water a second (any fluid in {@code #minecraft:water} or
 * {@code #createevenmorerecipes:earth_waters}) spins it at {@value #RPM} RPM with {@value #CAPACITY} SU per RPM. A quarter of
 * the water is lost as spray, so a closed loop needs make-up water ({@value #RETURNED} mB of the same water leave through the
 * tailwater tank).
 */
public class HydroTurbineBlockEntity extends TankGeneratorBlockEntity {

    public static final int RPM = 32;
    public static final double CAPACITY = 128;
    public static final int INTAKE = 100;
    public static final int RETURNED = 75;

    private static final TagKey<Fluid> EARTH_WATERS =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "earth_waters"));

    public HydroTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, null);
    }

    @Override
    protected @Nullable Draw drawFor(Fluid fluid) {
        Fluid water = source(fluid);
        return water.is(FluidTags.WATER) || water.is(EARTH_WATERS) ? new Draw(INTAKE, water, RETURNED, 1f) : null;
    }

    @Override
    public boolean takesRotor() {
        return true;
    }

    @Override
    protected int rpm() {
        return RPM;
    }
}
