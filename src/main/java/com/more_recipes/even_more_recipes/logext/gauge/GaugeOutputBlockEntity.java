package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Output: a redstone signal (15 or 0, every side of the plate, also its comparator) for the gauge's state, chosen on the
 * plate: satisfied, short (nothing on its way covers it) or requesting (a delivery covers it). Create's gauge can already power a
 * Redstone Link when satisfied; this plate is wired on the spot and has the two other states. It looks every
 * {@value #CHECK_TICKS} ticks (a few booleans, no stock lookup: the gauge's own check fills them).
 */
public class GaugeOutputBlockEntity extends GaugeExtBlockEntity {

    public static final int CHECK_TICKS = 10;

    private ScrollOptionBehaviour<GaugeOutputMode> mode;
    private int signal;
    private int checkIn = 1;

    public GaugeOutputBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        mode = new ScrollOptionBehaviour<>(GaugeOutputMode.class, Component.translatable(KEY + "output.label"), this,
            new VaultFilterBlockEntity.PlateSlot());
        mode.withCallback(v -> checkIn = 1);
        behaviours.add(mode);
    }

    public GaugeOutputMode mode() {
        return mode == null ? GaugeOutputMode.SATISFIED : mode.get();
    }

    /** Whether the mode's state holds for the gauge's panels that have an item set. */
    public static boolean holds(GaugeOutputMode mode, List<FactoryPanelBehaviour> panels) {
        boolean any = false;
        for (FactoryPanelBehaviour panel : panels) {
            if (panel.getFilter().isEmpty())
                continue;
            any = true;
            switch (mode) {
                case SATISFIED -> { if (!panel.satisfied) return false; }
                case SHORT -> { if (!panel.satisfied && !panel.promisedSatisfied) return true; }
                case REQUESTING -> { if (!panel.satisfied && panel.promisedSatisfied) return true; }
            }
        }
        return mode == GaugeOutputMode.SATISFIED && any;
    }

    @Override
    public int redstoneSignal() {
        return signal;
    }

    @Override
    public int comparatorSignal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --checkIn > 0)
            return;
        checkIn = CHECK_TICKS;
        int now = holds(mode(), panels()) ? 15 : 0;
        if (now == signal)
            return;
        signal = now;
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
    }

    private MutableComponent state() {
        return Component.translatable(KEY + (signal > 0 ? "output.on" : "output.off"),
            Component.translatable(mode().getTranslationKey()));
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(state());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(state(), signal > 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
