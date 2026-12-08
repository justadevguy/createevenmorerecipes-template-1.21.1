package com.more_recipes.even_more_recipes.fluids.railtank;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A Rail Tank on a contraption or train: an isolated tank copy (capacity + fluid), written back when the contraption stops. */
public class RailTankMountedStorage extends WrapperMountedFluidStorage<FluidTank> {

    public static final MapCodec<RailTankMountedStorage> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity").forGetter(s -> s.wrapped.getCapacity()),
        FluidStack.OPTIONAL_CODEC.fieldOf("fluid").forGetter(s -> s.wrapped.getFluid())
    ).apply(i, RailTankMountedStorage::new));

    RailTankMountedStorage(int capacity, FluidStack fluid) {
        super(RailTanks.MOUNTED.get(), new FluidTank(capacity));
        this.wrapped.setFluid(fluid);
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (be instanceof RailTankBlockEntity tank) {
            tank.tank().setFluid(wrapped.getFluid());
            tank.onFluidChanged();
        }
    }

    static RailTankMountedStorage fromTank(RailTankBlockEntity be) {
        return new RailTankMountedStorage(be.tank().getCapacity(), be.tank().getFluid().copy());
    }
}
