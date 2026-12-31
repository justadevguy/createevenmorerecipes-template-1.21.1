package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import org.jetbrains.annotations.Nullable;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Fresh water meeting brine through a membrane turns the shaft; the two leave as one stream of brackish water. */
public class SalinityUnitBlockEntity extends TankGeneratorBlockEntity {
    public static final int RPM = 16;
    public static final double CAPACITY = 64;
    public static final int INTAKE = 250;
    public static final int FRESH = 250;

    public SalinityUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, stack -> isFresh(stack.getFluid()));
    }

    private static boolean isFresh(Fluid fluid) {
        Fluid still = source(fluid);
        return still == Fluids.WATER || still == Fluids3.SOFT_WATER.source().get() || still == Fluids3.POTABLE_WATER.source().get()
            || still == Fluids3.RAIN_WATER.source().get();
    }

    @Override
    protected @Nullable Draw drawFor(Fluid fluid) {
        if (source(fluid) != ExpansionFluids.BRINE.source().get())
            return null;
        return new Draw(INTAKE, Fluids2.BRACKISH_WATER.source().get(), INTAKE + FRESH, 1f);
    }

    @Override
    protected boolean needsBoost() {
        return true;
    }

    @Override
    protected int boostUse() {
        return FRESH;
    }

    @Override
    protected int rpm() {
        return RPM;
    }
}
