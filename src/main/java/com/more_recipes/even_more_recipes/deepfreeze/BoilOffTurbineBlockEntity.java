package com.more_recipes.even_more_recipes.deepfreeze;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * The Boil-Off Turbine: Liquid Nitrogen boiling back to gas spins it. Every step ({@value #INTAKE} mB a second) it draws Liquid
 * Nitrogen and returns {@value #RETURNED} mB of Nitrogen gas, at {@value #RPM} RPM with {@value #CAPACITY} SU per RPM
 * (= {@code RPM x CAPACITY / INTAKE} = 25.6 SU-seconds per mB). Making a mB of Liquid Nitrogen costs several times that (dry air
 * chilled, then split in the Air Separation Plant), so the round trip is far below 100%; there is no boost tank.
 */
public class BoilOffTurbineBlockEntity extends TankGeneratorBlockEntity {

    public static final int RPM = 32;
    public static final double CAPACITY = 8;
    public static final int INTAKE = 10;
    public static final int RETURNED = 10;

    public BoilOffTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, null);
    }

    @Override
    protected @Nullable Draw drawFor(Fluid fluid) {
        if (source(fluid) != ExpansionFluids.LIQUID_NITROGEN.source().get())
            return null;
        return new Draw(INTAKE, ExpansionFluids.NITROGEN.source().get(), RETURNED, 1f);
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
