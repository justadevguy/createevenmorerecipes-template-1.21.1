package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Dial: an analog redstone signal sets the gauge's target. Signal 15 = the full amount set on the plate (scroll,
 * {@value #MIN_FULL} to {@value #MAX_FULL}, the range of Create's own target board, default {@value #DEFAULT_FULL}), signal 0 =
 * target 0 (the gauge rests), in proportion between, rounded. The amount is in the panel's own unit (items or stacks, as set on the
 * gauge). The Dial owns the target of every active panel of the gauge: it writes it when the signal changes and every
 * {@value #APPLY_TICKS} ticks, so a target set by hand is put back.
 */
public class GaugeDialBlockEntity extends GaugeExtBlockEntity {

    public static final int MIN_FULL = 1;
    public static final int MAX_FULL = 100;
    public static final int DEFAULT_FULL = 64;
    public static final int APPLY_TICKS = 20;

    private ScrollValueBehaviour full;
    private int applyIn = APPLY_TICKS;

    public GaugeDialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        full = new ScrollValueBehaviour(Component.translatable(KEY + "dial.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT_FULL; }
        };
        full.between(MIN_FULL, MAX_FULL);
        full.withCallback(v -> apply());
        behaviours.add(full);
    }

    public int full() {
        return full == null ? DEFAULT_FULL : full.getValue();
    }

    public int signal() {
        return level == null ? 0 : level.getBestNeighborSignal(worldPosition);
    }

    /** The target for a signal strength. */
    public static int targetFor(int full, int signal) {
        return Math.round(full * Math.clamp(signal, 0, 15) / 15f);
    }

    public int targetAmount() {
        return targetFor(full(), signal());
    }

    /** Server: write the target into every active panel that has another one. */
    public void apply() {
        if (level == null || level.isClientSide)
            return;
        FactoryPanelBlockEntity gauge = gauge();
        if (gauge == null)
            return;
        int target = targetAmount();
        boolean changed = false;
        for (FactoryPanelBehaviour panel : panels()) {
            if (panel.count == target)
                continue;
            panel.count = target;
            panel.resetTimerSlightly();
            changed = true;
        }
        if (changed) {
            gauge.redraw = true;
            gauge.setChanged();
            gauge.sendData();
        }
    }

    @Override
    protected void attached(FactoryPanelBlockEntity gauge) {
        apply();
    }

    @Override
    public void onNeighborChanged() {
        apply();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --applyIn > 0)
            return;
        applyIn = APPLY_TICKS;
        apply();
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "dial.readout", signal(), targetAmount(), full()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "dial.readout", signal(), targetAmount(), full()), ChatFormatting.GOLD));
    }
}
