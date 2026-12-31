package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.supply.FluidGauge;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeExt;
import com.more_recipes.even_more_recipes.logext.gauge.GaugePriorities;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.packagerLink.RequestPromiseQueue;

import net.minecraft.world.item.ItemStack;

/**
 * Hooks of the Factory Gauge Logistics Extensions ({@link GaugeExt}; guide {@code guide/systems/logistics-extensions.md}).
 * A gauge with no extension pays one null test per hook. Separate from {@code FactoryPanelBehaviourMixin} (the gauge tiers),
 * which multiplies the same request's amounts: Priority here sees the batched amount Create checks.
 */
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourLogExtMixin {

    /** The network whose summary {@code tickRequests} is checking right now (Priority). */
    @Unique
    private UUID createevenmorerecipes$checkedNetwork;

    @Unique
    private FactoryPanelBehaviour createevenmorerecipes$self() {
        return (FactoryPanelBehaviour) (Object) this;
    }

    /** Gauge Eco: skip the per-tick stock check while the target is covered (two call sites: client virtual and server). */
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;tickStorageMonitor()V"), remap = false)
    private boolean createevenmorerecipes$eco(FactoryPanelBehaviour panel) {
        return GaugeExt.shouldMonitor(panel);
    }

    /** Gauge Gate: a shut gate pauses requests and restock orders like a redstone signal does. */
    @ModifyExpressionValue(method = "tickRequests", at = @At(value = "FIELD",
        target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;redstonePowered:Z"), remap = false)
    private boolean createevenmorerecipes$gate(boolean powered) {
        return GaugeExt.paused(createevenmorerecipes$self(), powered);
    }

    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagerLink/LogisticsManager;getSummaryOfNetwork(Ljava/util/UUID;Z)Lcom/simibubi/create/content/logistics/packager/InventorySummary;"),
        remap = false)
    private InventorySummary createevenmorerecipes$rememberNetwork(UUID network, boolean accurate, Operation<InventorySummary> original) {
        createevenmorerecipes$checkedNetwork = network;
        return original.call(network, accurate);
    }

    /** Gauge Priority: an input's stock minus what higher-priority gauges hold back. */
    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packager/InventorySummary;getCountOf(Lnet/minecraft/world/item/ItemStack;)I"),
        remap = false)
    private int createevenmorerecipes$priorityStock(InventorySummary summary, ItemStack stack, Operation<Integer> original) {
        int count = original.call(summary, stack);
        int held = GaugePriorities.heldBack(createevenmorerecipes$checkedNetwork, stack, GaugeExt.priorityOf(createevenmorerecipes$self()));
        // Gauges claim fluid in buckets; the summary counts it in mB.
        if (FluidStock.is(stack))
            held = FluidGauge.mb(held);
        return held == 0 ? count : Math.max(0, count - held);
    }

    /** Gauge Priority for restockers. */
    @WrapOperation(method = "tryRestock", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagerLink/LogisticsManager;getStockOf(Ljava/util/UUID;Lnet/minecraft/world/item/ItemStack;Lcom/simibubi/create/content/logistics/packager/IdentifiedInventory;)I"),
        remap = false)
    private int createevenmorerecipes$priorityRestock(UUID network, ItemStack stack, @Nullable IdentifiedInventory ignored,
                                                     Operation<Integer> original) {
        int count = original.call(network, stack, ignored);
        int held = GaugePriorities.heldBack(network, stack, GaugeExt.priorityOf(createevenmorerecipes$self()));
        return held == 0 ? count : Math.max(0, count - held);
    }

    /** Gauge Ledger: every promise a request or restock order makes. */
    @WrapOperation(method = {"tickRequests", "tryRestock"}, at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagerLink/RequestPromiseQueue;add(Lcom/simibubi/create/content/logistics/packagerLink/RequestPromise;)V"),
        remap = false)
    private void createevenmorerecipes$ledger(RequestPromiseQueue queue, RequestPromise promise, Operation<Void> original) {
        original.call(queue, promise);
        GaugeExt.promised(createevenmorerecipes$self(), promise.promisedStack);
    }
}
