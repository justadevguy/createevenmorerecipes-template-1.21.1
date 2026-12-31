package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Eco: the performance extension. Create's gauge checks its network stock every tick; while its target is covered
 * (in stock, or promised and on its way) a gauge with a Gauge Eco checks only every N seconds (scroll on the plate,
 * {@value #MIN_SECONDS} to {@value #MAX_SECONDS}, default {@value #DEFAULT_SECONDS}). A short gauge still checks every tick, so
 * requests are not delayed; a gauge that just ran short notices within the interval. Counts the checks it saved.
 */
public class GaugeEcoBlockEntity extends GaugeExtBlockEntity {

    public static final int MIN_SECONDS = 1;
    public static final int MAX_SECONDS = 10;
    public static final int DEFAULT_SECONDS = 2;
    public static final int SYNC_TICKS = 100;

    private ScrollValueBehaviour seconds;
    private long saved;
    private boolean dirty;
    private int syncIn;

    public GaugeEcoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        seconds = new ScrollValueBehaviour(Component.translatable(KEY + "eco.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT_SECONDS; }
        };
        seconds.between(MIN_SECONDS, MAX_SECONDS);
        seconds.withFormatter(v -> v + "s");
        behaviours.add(seconds);
    }

    public int seconds() {
        return seconds == null ? DEFAULT_SECONDS : seconds.getValue();
    }

    @Override
    public int ecoTicks() {
        return seconds() * 20;
    }

    @Override
    public void skipped() {
        saved++;
        dirty = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && --syncIn <= 0) {
            syncIn = SYNC_TICKS;
            dirty = false;
            setChanged();
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Saved", saved);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        saved = tag.getLong("Saved");
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "eco.every", seconds()), Component.translatable(KEY + "eco.saved", saved));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "eco.every", seconds()), ChatFormatting.GREEN));
        tooltip.add(line(Component.translatable(KEY + "eco.saved", saved), ChatFormatting.GRAY));
    }
}
