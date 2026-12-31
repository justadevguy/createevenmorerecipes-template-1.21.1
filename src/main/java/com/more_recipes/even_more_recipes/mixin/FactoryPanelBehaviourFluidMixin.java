package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.supply.FluidStockLinkBlockEntity;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.supply.FluidGauge;
import com.more_recipes.even_more_recipes.supply.FluidMarkerItem;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.packagerLink.RequestPromiseQueue;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.google.common.collect.Multimap;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Factory Gauge fluid mode ({@link FluidGauge}): a gauge filtering a fluid stand-in counts in buckets. The priority puts these
 * wraps outside those of {@code FactoryPanelBehaviourLogExtMixin} on the same calls, so that one always sees mB.
 */
@Mixin(value = FactoryPanelBehaviour.class, priority = 1100)
public abstract class FactoryPanelBehaviourFluidMixin {

    @org.spongepowered.asm.mixin.Unique
    private FactoryPanelBehaviour createevenmorerecipes$panel() {
        return (FactoryPanelBehaviour) (Object) this;
    }

    /** A marker put into a gauge becomes its fluid's stand-in. */
    @ModifyVariable(method = "setFilter", at = @At("HEAD"), argsOnly = true, remap = false)
    private ItemStack createevenmorerecipes$marker(ItemStack stack) {
        if (!(stack.getItem() instanceof FluidMarkerItem) || FluidStock.fluid(stack).isEmpty())
            return stack;
        return FluidStock.of(FluidStock.fluid(stack));
    }

    @Inject(method = "getLevelInStorage", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$level(CallbackInfoReturnable<Integer> cir) {
        FactoryPanelBehaviour panel = createevenmorerecipes$panel();
        if (FluidGauge.isFluid(panel) && !panel.blockEntity.isVirtual() && !panel.getWorld().isClientSide())
            cir.setReturnValue(FluidGauge.level(panel));
    }

    @ModifyReturnValue(method = "getPromised", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$promisedBuckets(int promised) {
        FactoryPanelBehaviour panel = createevenmorerecipes$panel();
        return FluidGauge.isFluid(panel) && !panel.getWorld().isClientSide() ? FluidGauge.buckets(promised) : promised;
    }

    @Inject(method = "tryRestock", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$restock(CallbackInfo ci) {
        FactoryPanelBehaviour panel = createevenmorerecipes$panel();
        if (!FluidGauge.isFluid(panel))
            return;
        FluidGauge.restock(panel);
        ci.cancel();
    }

    /**
     * Recipe inputs compare in buckets, and only with what can be sent: fluid without empty canisters would go missing from
     * the order while the gauge still promised its output.
     */
    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packager/InventorySummary;getCountOf(Lnet/minecraft/world/item/ItemStack;)I"),
        remap = false)
    private int createevenmorerecipes$inputBuckets(InventorySummary summary, ItemStack stack, Operation<Integer> original,
                                                    @Local UUID network) {
        int count = original.call(summary, stack);
        return FluidStock.is(stack)
            ? (int) (Math.min(count, FluidStockLinkBlockEntity.shippable(network, stack, null)) / FluidGauge.BUCKET) : count;
    }

    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagerLink/LogisticsManager;findPackagersForRequest(Ljava/util/UUID;Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;Lcom/simibubi/create/content/logistics/packager/IdentifiedInventory;Ljava/lang/String;)Lcom/google/common/collect/Multimap;"),
        remap = false)
    private Multimap<?, ?> createevenmorerecipes$orderMb(UUID network, PackageOrderWithCrafts order, IdentifiedInventory ignored,
                                                         String address, Operation<Multimap<?, ?>> original) {
        return original.call(network, FluidGauge.inMb(order), ignored, address);
    }

    @WrapOperation(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/packagerLink/RequestPromiseQueue;add(Lcom/simibubi/create/content/logistics/packagerLink/RequestPromise;)V"),
        remap = false)
    private void createevenmorerecipes$promiseMb(RequestPromiseQueue queue, RequestPromise promise, Operation<Void> original) {
        BigItemStack stack = promise.promisedStack;
        original.call(queue, FluidStock.is(stack.stack)
            ? new RequestPromise(new BigItemStack(stack.stack, FluidGauge.mb(stack.count))) : promise);
    }
}
