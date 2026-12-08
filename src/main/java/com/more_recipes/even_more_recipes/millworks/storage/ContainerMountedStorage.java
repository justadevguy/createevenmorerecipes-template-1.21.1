package com.more_recipes.even_more_recipes.millworks.storage;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.codec.CreateCodecs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A shipping container's 54 slots on a contraption (an isolated copy; written back when the contraption stops). */
public class ContainerMountedStorage extends WrapperMountedItemStorage<ItemStackHandler> {

    public static final MapCodec<ContainerMountedStorage> CODEC = CreateCodecs.ITEM_STACK_HANDLER.xmap(
        ContainerMountedStorage::new, storage -> storage.wrapped).fieldOf("value");

    ContainerMountedStorage(ItemStackHandler handler) {
        super(MillStorage.CONTAINER_MOUNTED.get(), handler);
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (be instanceof ShippingContainerBlockEntity container) {
            for (int i = 0; i < MillStorage.CONTAINER_SLOTS; i++)
                container.inventory().setItem(i, i < wrapped.getSlots() ? wrapped.getStackInSlot(i) : net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    @Override
    public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureBlockInfo info) {
        return false;
    }

    static ContainerMountedStorage from(ShippingContainerBlockEntity be) {
        return new ContainerMountedStorage(copyToItemStackHandler(be.handler()));
    }
}
