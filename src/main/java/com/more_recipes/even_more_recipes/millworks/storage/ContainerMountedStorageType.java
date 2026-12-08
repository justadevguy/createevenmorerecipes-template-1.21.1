package com.more_recipes.even_more_recipes.millworks.storage;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ContainerMountedStorageType extends MountedItemStorageType<ContainerMountedStorage> {

    public ContainerMountedStorageType() {
        super(ContainerMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public ContainerMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        return be instanceof ShippingContainerBlockEntity container ? ContainerMountedStorage.from(container) : null;
    }
}
