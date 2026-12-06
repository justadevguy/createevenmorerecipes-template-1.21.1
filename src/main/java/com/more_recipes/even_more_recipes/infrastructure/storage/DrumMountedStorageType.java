package com.more_recipes.even_more_recipes.infrastructure.storage;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DrumMountedStorageType extends MountedFluidStorageType<DrumMountedStorage> {

    public DrumMountedStorageType() {
        super(DrumMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public DrumMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        return be instanceof SteelDrumBlockEntity drum ? DrumMountedStorage.fromDrum(drum) : null;
    }
}
