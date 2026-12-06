package com.more_recipes.even_more_recipes.infrastructure.storage;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SiloMountedStorageType extends MountedItemStorageType<SiloMountedStorage> {

    public SiloMountedStorageType() {
        super(SiloMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public SiloMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        return be instanceof SteelSiloBlockEntity silo ? SiloMountedStorage.fromSilo(silo) : null;
    }
}
