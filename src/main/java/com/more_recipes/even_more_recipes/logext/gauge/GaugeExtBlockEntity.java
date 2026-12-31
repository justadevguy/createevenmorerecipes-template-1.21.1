package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Logistics Extension on a Factory Gauge block (also this mod's Advanced and Parallel gauges, which are Create's gauge block
 * with a tier on each panel). It registers with the block's {@link GaugeExt} and acts on every active panel of the block.
 */
public abstract class GaugeExtBlockEntity extends LogExtBlockEntity implements GaugeExtPart {

    protected GaugeExtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LogExtKind.GAUGE);
    }

    /** The gauge block this sits on (null when it is not attached). */
    public @Nullable FactoryPanelBlockEntity gauge() {
        return isAttached() && target() instanceof FactoryPanelBlockEntity gauge ? gauge : null;
    }

    /** The active panels of the gauge block (empty when not attached). */
    public List<FactoryPanelBehaviour> panels() {
        FactoryPanelBlockEntity gauge = gauge();
        List<FactoryPanelBehaviour> out = new ArrayList<>(4);
        if (gauge != null)
            for (FactoryPanelBehaviour panel : gauge.panels.values())
                if (panel.isActive())
                    out.add(panel);
        return out;
    }

    @Override
    protected final void attach(BlockEntity newTarget) {
        if (newTarget instanceof FactoryPanelBlockEntity gauge) {
            GaugeExt.of(gauge).add(this);
            attached(gauge);
        }
    }

    @Override
    protected final void detach(BlockEntity oldTarget) {
        if (oldTarget instanceof FactoryPanelBlockEntity gauge) {
            GaugeExt.of(gauge).remove(this);
            detached(gauge);
        }
    }

    protected void attached(FactoryPanelBlockEntity gauge) {}

    protected void detached(FactoryPanelBlockEntity gauge) {}

    /** True while this extension holds the gauge's requests back (Gauge Gate); the whole gauge block. */
    public boolean closes() {
        return false;
    }

    /** Per panel: by default the same answer for every panel ({@link #closes()}); the Gauge Guard looks at one panel. */
    @Override
    public boolean closes(FactoryPanelBehaviour panel) {
        return closes();
    }

    /** Ticks between stock checks while the gauge is satisfied (Gauge Eco); 0 = no change. */
    public int ecoTicks() {
        return 0;
    }

    /** Request priority (Gauge Priority); 0 = a plain gauge. */
    public int priority() {
        return 0;
    }

    /** A stock check was skipped by an Eco extension. */
    public void skipped() {}

    /** A panel of the gauge promised {@code count} of {@code stack} (it sent a request or a restock order). */
    public void promised(ItemStack stack, int count) {}
}
