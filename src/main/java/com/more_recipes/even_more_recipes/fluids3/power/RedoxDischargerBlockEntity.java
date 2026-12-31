package com.more_recipes.even_more_recipes.fluids3.power;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * The Redox Discharger: the generating half of the Redox Flow Battery. {@value #INTAKE} mB a second of Charged Electrolyte spin it
 * at {@value #RPM} RPM with {@value #CAPACITY} SU per RPM; the same amount leaves as Discharged Electrolyte. The Redox Charger
 * (see {@link RedoxChargerBlockEntity}) spends 64 SU-seconds per mB, the Discharger gives back 44.8: {@code 70%} of what went in.
 */
public class RedoxDischargerBlockEntity extends TankGeneratorBlockEntity {

    public static final int RPM = 64;
    public static final double CAPACITY = 70;
    public static final int INTAKE = 100;

    public RedoxDischargerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, null);
    }

    @Override
    protected @Nullable Draw drawFor(Fluid fluid) {
        return source(fluid) == Fluids3.CHARGED_ELECTROLYTE.source().get()
            ? new Draw(INTAKE, Fluids3.DISCHARGED_ELECTROLYTE.source().get(), INTAKE, 1f) : null;
    }

    @Override
    protected int rpm() {
        return RPM;
    }
}
