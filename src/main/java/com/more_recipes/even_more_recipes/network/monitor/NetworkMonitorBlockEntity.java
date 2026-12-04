package com.more_recipes.even_more_recipes.network.monitor;

import java.util.List;
import java.util.UUID;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the network the monitor watches. The item stores it as {@code Freq}, as Create's linked items do. */
public class NetworkMonitorBlockEntity extends SmartBlockEntity {

    private UUID network;

    public NetworkMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public UUID network() {
        return network;
    }

    public void tune(UUID network) {
        this.network = network;
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
    }
}
