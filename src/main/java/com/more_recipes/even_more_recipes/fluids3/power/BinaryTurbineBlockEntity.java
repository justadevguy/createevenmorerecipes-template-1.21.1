package com.more_recipes.even_more_recipes.fluids3.power;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Binary-Cycle Turbine: runs on the heat of a Geothermal Well, with no fuel. Geothermal Brine ({@value #BRINE_INTAKE} mB a
 * second, leaves as Spent Brine) or the better Geothermal Steam ({@value #STEAM_INTAKE} mB a second, x{@value #STEAM_FACTOR}
 * capacity, leaves as {@value #STEAM_RETURNED} mB of Condensate) spins it at {@value #RPM} RPM with {@value #CAPACITY} SU per
 * RPM. Boiler Feedwater in the working-fluid tank ({@value #BOOST_USE} mB a second) adds x{@value #BOOST_FACTOR}.
 */
public class BinaryTurbineBlockEntity extends TankGeneratorBlockEntity {

    public static final int RPM = 64;
    public static final double CAPACITY = 96;
    public static final int BRINE_INTAKE = 20;
    public static final int STEAM_INTAKE = 16;
    public static final int STEAM_RETURNED = 8;
    public static final float STEAM_FACTOR = 1.5f;
    public static final int BOOST_USE = 5;
    public static final float BOOST_FACTOR = 1.25f;

    public BinaryTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, stack -> source(stack.getFluid()) == Fluids3.BOILER_FEEDWATER.source().get());
    }

    @Override
    protected @Nullable Draw drawFor(Fluid fluid) {
        Fluid f = source(fluid);
        if (f == Fluids3.GEOTHERMAL_BRINE.source().get())
            return new Draw(BRINE_INTAKE, Fluids3.SPENT_BRINE.source().get(), BRINE_INTAKE, 1f);
        if (f == Fluids3.GEOTHERMAL_STEAM.source().get())
            return new Draw(STEAM_INTAKE, Fluids3.CONDENSATE.source().get(), STEAM_RETURNED, STEAM_FACTOR);
        return null;
    }

    @Override
    public boolean takesRotor() {
        return true;
    }

    @Override
    protected int rpm() {
        return RPM;
    }

    @Override
    protected float boostFactor() {
        return BOOST_FACTOR;
    }

    @Override
    protected int boostUse() {
        return BOOST_USE;
    }
}
