package com.more_recipes.even_more_recipes.infrastructure.storage;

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

/** One silo block's 20 slots on a contraption (like the Item Vault: every block is mounted on its own). */
public class SiloMountedStorage extends WrapperMountedItemStorage<ItemStackHandler> {

    public static final MapCodec<SiloMountedStorage> CODEC = CreateCodecs.ITEM_STACK_HANDLER.xmap(
        SiloMountedStorage::new, storage -> storage.wrapped).fieldOf("value");

    SiloMountedStorage(ItemStackHandler handler) {
        super(InfraStorage.SILO_MOUNTED.get(), handler);
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (be instanceof SteelSiloBlockEntity silo)
            silo.applyInventoryToBlock(wrapped);
    }

    @Override
    public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureBlockInfo info) {
        return false;
    }

    static SiloMountedStorage fromSilo(SteelSiloBlockEntity silo) {
        // The block's own handler reports changes to the world; mount an isolated copy.
        return new SiloMountedStorage(copyToItemStackHandler(silo.getInventoryOfBlock()));
    }
}
