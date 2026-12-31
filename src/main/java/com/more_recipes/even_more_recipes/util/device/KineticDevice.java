package com.more_recipes.even_more_recipes.util.device;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** {@link SmartDevice} on a shaft; the stress comes from {@code BlockKit.stress}. */
public abstract class KineticDevice extends KineticBlockEntity implements Device {
    protected final DeviceParts parts = new DeviceParts(this);

    protected KineticDevice(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public DeviceParts parts() {
        return parts;
    }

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
        boolean stress = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return parts.goggles(tooltip) || stress;
    }
}
