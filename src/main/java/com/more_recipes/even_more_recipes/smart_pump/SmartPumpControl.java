package com.more_recipes.even_more_recipes.smart_pump;

import net.neoforged.neoforge.fluids.FluidStack;

/**
 * What the Smart Mechanical Pump mixins ask of the pump's block entity. Implemented by SmartPumpBlockEntity; the
 * mixins only see this interface, so the block entity is free to change how it decides.
 * <ul>
 * <li>{@code SmartPumpFilterMixin} ({@code FluidTransportBehaviour.canPullFluidFrom}): {@link #allowsFluid}.</li>
 * <li>{@code PumpBlockEntityMixin} / {@code PumpFluidTransferBehaviourMixin} (pump pressure): {@link #isPumping};
 * a pump that is not pumping makes no pressure. The block entity must call {@code updatePressureChange()} whenever
 * {@link #isPumping} flips, so the pipes see the new pressure.</li>
 * <li>{@code FluidNetworkSmartPumpMixin} ({@code FluidNetwork.tick}): every pipe network whose path runs through the
 * pump moves at most {@link #flowBudget} mB this tick, and reports what it really moved through
 * {@link #onFluidMoved}.</li>
 * </ul>
 */
public interface SmartPumpControl {

    /** May this fluid enter the pump (filter, with the invert setting applied)? Empty fluid: true. */
    boolean allowsFluid(FluidStack fluid);

    /** False when the pump is held still (redstone, metering with nothing left to pump, stock demand met). */
    boolean isPumping();

    /**
     * mB the pump may still move during the current game tick, never negative; {@link Integer#MAX_VALUE} when
     * unlimited. Several networks can run through one pump, so this is a budget that {@link #onFluidMoved} spends
     * and the block entity refills once per tick.
     */
    int flowBudget();

    /** Server only: a pipe network just moved {@code amount} mB (> 0) of fluid through this pump. */
    void onFluidMoved(int amount);
}
