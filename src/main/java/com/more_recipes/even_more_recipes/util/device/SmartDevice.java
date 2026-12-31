package com.more_recipes.even_more_recipes.util.device;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of a device without a shaft: declare tanks, slots and the cycle on {@code parts} in the constructor. A subclass with its own
 * fields overrides {@code write} / {@code read} and calls super. Register with {@code BlockKit...device()}.
 */
public abstract class SmartDevice extends SmartBlockEntity implements Device, IHaveGoggleInformation {
    protected final DeviceParts parts = new DeviceParts(this);

    protected SmartDevice(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public DeviceParts parts() {
        return parts;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        parts.tick();
    }

    @Override
    public void destroy() {
        super.destroy();
        parts.drop(level, worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        parts.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        parts.read(tag, registries);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        return parts.goggles(tooltip);
    }
}
