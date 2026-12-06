package com.more_recipes.even_more_recipes.infrastructure.storage;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A Steel Drum on a contraption: a plain isolated tank copy, written back when the contraption stops. */
public class DrumMountedStorage extends WrapperMountedFluidStorage<FluidTank> {

    public static final MapCodec<DrumMountedStorage> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity").forGetter(s -> s.wrapped.getCapacity()),
        FluidStack.OPTIONAL_CODEC.fieldOf("fluid").forGetter(s -> s.wrapped.getFluid())
    ).apply(i, DrumMountedStorage::new));

    DrumMountedStorage(int capacity, FluidStack fluid) {
        super(InfraStorage.DRUM_MOUNTED.get(), new FluidTank(capacity));
        this.wrapped.setFluid(fluid);
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (be instanceof SteelDrumBlockEntity drum)
            drum.tank().setFluid(wrapped.getFluid());
    }

    static DrumMountedStorage fromDrum(SteelDrumBlockEntity drum) {
        return new DrumMountedStorage(drum.tank().getCapacity(), drum.tank().getFluid().copy());
    }
}
