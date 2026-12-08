package com.more_recipes.even_more_recipes.fluids.railtank;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RailTankMountedStorageType extends MountedFluidStorageType<RailTankMountedStorage> {

    public RailTankMountedStorageType() {
        super(RailTankMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public RailTankMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        return be instanceof RailTankBlockEntity tank ? RailTankMountedStorage.fromTank(tank) : null;
    }
}
