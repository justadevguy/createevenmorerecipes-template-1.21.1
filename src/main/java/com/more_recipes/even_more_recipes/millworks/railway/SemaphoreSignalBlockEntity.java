package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the bound Train Signal every {@link #CHECK_INTERVAL} ticks (GREEN = clear, YELLOW = caution, anything else = stop)
 * and writes the aspect into both halves of the post.
 */
public class SemaphoreSignalBlockEntity extends SmartBlockEntity {

    public static final int CHECK_INTERVAL = 10;
    /** Longest distance, in blocks, between a semaphore and its Train Signal. */
    public static final int MAX_RANGE = 32;

    @Nullable
    private BlockPos target;

    public SemaphoreSignalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Nullable
    public BlockPos target() {
        return target;
    }

    /** True when {@code signal} is a Train Signal block within {@link #MAX_RANGE}; then the semaphore is bound to it. */
    public boolean bind(BlockPos signal) {
        if (level == null || !AllBlocks.TRACK_SIGNAL.has(level.getBlockState(signal))
            || SableCompat.distanceSqr(level, worldPosition, signal) > MAX_RANGE * MAX_RANGE)
            return false;
        target = signal.immutable();
        setChanged();
        update();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && level.getGameTime() % CHECK_INTERVAL == 0)
            update();
    }

    private void update() {
        if (level == null || level.isClientSide)
            return;
        SemaphoreSignalBlock.Aspect aspect = SemaphoreSignalBlock.Aspect.STOP;
        if (target != null && level.isLoaded(target) && level.getBlockEntity(target) instanceof SignalBlockEntity signal) {
            aspect = switch (signal.getState()) {
                case GREEN -> SemaphoreSignalBlock.Aspect.CLEAR;
                case YELLOW -> SemaphoreSignalBlock.Aspect.CAUTION;
                default -> SemaphoreSignalBlock.Aspect.STOP;
            };
        }
        for (BlockPos pos : new BlockPos[] {worldPosition, worldPosition.above()}) {
            BlockState state = level.getBlockState(pos);
            if (state.is(getBlockState().getBlock()) && state.getValue(SemaphoreSignalBlock.ASPECT) != aspect)
                level.setBlock(pos, state.setValue(SemaphoreSignalBlock.ASPECT, aspect), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (target != null)
            tag.putLong("Target", target.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        target = tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
    }
}
