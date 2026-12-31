package com.more_recipes.even_more_recipes.logext.gauge;

import com.more_recipes.even_more_recipes.supply.FluidGauge;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

/**
 * The extensions on one Factory Gauge block (guide: {@code guide/systems/logistics-extensions.md}). A gauge block holds up to
 * four panels; an extension changes all of them. {@code FactoryPanelBehaviourLogExtMixin} asks this class at four points of
 * Create's panel code: the stock check every tick (Eco), the redstone pause before a request (Gate), the network stock a
 * request is checked against (Priority) and every promise the panel makes (Ledger). A gauge that never had an extension has
 * no {@code GaugeExt} at all, so those checks cost one null test. Several of a kind: any shut Gate pauses, the shortest Eco
 * interval counts, the highest Priority counts.
 */
public final class GaugeExt {

    private final FactoryPanelBlockEntity gauge;
    private final List<GaugeExtPart> extensions = new ArrayList<>();

    public GaugeExt(FactoryPanelBlockEntity gauge) {
        this.gauge = gauge;
    }

    public static GaugeExt of(FactoryPanelBlockEntity gauge) {
        return ((GaugeExtHolder) gauge).logext$gaugeExt();
    }

    /** The extensions of the panel's gauge block, or null when there are none. */
    public static @Nullable GaugeExt peek(FactoryPanelBehaviour panel) {
        if (!(panel.blockEntity instanceof GaugeExtHolder holder))
            return null;
        GaugeExt ext = holder.logext$gaugeExtIfAny();
        return ext == null || ext.extensions.isEmpty() ? null : ext;
    }

    public FactoryPanelBlockEntity gauge() {
        return gauge;
    }

    public List<GaugeExtPart> extensions() {
        return extensions;
    }

    public void add(GaugeExtPart extension) {
        if (!extensions.contains(extension))
            extensions.add(extension);
    }

    public void remove(GaugeExtPart extension) {
        extensions.remove(extension);
    }

    /** Whether a Gauge Gate (or Guard, or Hub) holds the requests of {@code panel} back. */
    public boolean closed(FactoryPanelBehaviour panel) {
        for (GaugeExtPart e : extensions)
            if (e.closes(panel))
                return true;
        return false;
    }

    /** Ticks between stock checks while satisfied (0 = every tick, no Eco). */
    public int ecoTicks() {
        int best = 0;
        for (GaugeExtPart e : extensions) {
            int ticks = e.ecoTicks();
            if (ticks > 0 && (best == 0 || ticks < best))
                best = ticks;
        }
        return best;
    }

    /** Request priority of the panels (0 = a plain gauge). */
    public int priority() {
        int best = 0;
        for (GaugeExtPart e : extensions)
            best = Math.max(best, e.priority());
        return best;
    }

    // --- Calls from the mixin ---

    /**
     * Eco: whether the panel should check its stock this tick. While the panel's target is covered (in stock or on its way)
     * the check runs only every {@link #ecoTicks()} ticks, staggered by block position and slot.
     */
    public static boolean shouldMonitor(FactoryPanelBehaviour panel) {
        GaugeExt ext = peek(panel);
        if (ext == null || !panel.promisedSatisfied || panel.getWorld() == null || panel.getWorld().isClientSide)
            return true;
        int ticks = ext.ecoTicks();
        if (ticks <= 1)
            return true;
        long offset = (panel.getPos().hashCode() & 0xFF) + panel.slot.ordinal() * 5L;
        if ((panel.getWorld().getGameTime() + offset) % ticks == 0)
            return true;
        for (GaugeExtPart e : ext.extensions)
            e.skipped();
        return false;
    }

    /** Gate: the panel's redstone pause, with any shut Gauge Gate added. */
    public static boolean paused(FactoryPanelBehaviour panel, boolean redstonePowered) {
        if (redstonePowered)
            return true;
        GaugeExt ext = peek(panel);
        return ext != null && ext.closed(panel);
    }

    public static int priorityOf(FactoryPanelBehaviour panel) {
        GaugeExt ext = peek(panel);
        return ext == null ? 0 : ext.priority();
    }

    /** Ledger: the panel promised {@code promised} (a request or a restock order went out). */
    public static void promised(FactoryPanelBehaviour panel, BigItemStack promised) {
        GaugeExt ext = peek(panel);
        if (ext == null || promised == null || promised.stack.isEmpty())
            return;
        int count = FluidStock.is(promised.stack) ? FluidGauge.buckets(promised.count) : promised.count;
        for (GaugeExtPart e : ext.extensions)
            e.promised(promised.stack, count);
    }
}
