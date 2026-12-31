package com.more_recipes.even_more_recipes.mixin;

import java.util.Comparator;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.google.common.collect.Multimap;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import com.more_recipes.even_more_recipes.supply.FluidStockLinkBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.api.packager.InventoryIdentifier;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.more_recipes.even_more_recipes.supply.control.Reservations;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logistics2.link.LinkRanking;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;

/**
 * Priority Link and Reserve Link: where several links look at one inventory, Create picks one at random; the pick now
 * stays among the best-ranked ones (see LinkRanking).
 */
@Mixin(LogisticsManager.class)
public abstract class LogisticsManagerMixin {

    // Ordinal 0 is the pick from a group of links on one inventory (the later List.get calls read the order's stacks).
    @WrapOperation(method = "findPackagersForRequest", at = @At(value = "INVOKE",
        target = "Ljava/util/List;get(I)Ljava/lang/Object;", ordinal = 0), remap = false)
    private static Object createevenmorerecipes$pickBestRanked(List<?> group, int index, Operation<Object> original) {
        return LinkRanking.pick(group, index);
    }

    /**
     * A Fluid Stock Link offers the tank's fluid, not the packager's canisters: Create must not take it for one more link on
     * the same inventory and keep only one of them. It counts a tank once itself.
     */
    @Inject(method = "getInventoryIdentifierFromLink", at = @At("HEAD"), cancellable = true, remap = false)
    private static void createevenmorerecipes$fluidLink(LogisticallyLinkedBehaviour link,
                                                        CallbackInfoReturnable<InventoryIdentifier> cir) {
        if (link.blockEntity instanceof FluidStockLinkBlockEntity)
            cir.setReturnValue(null);
    }

    /**
     * Create closes an order (last link) only when its last entry is covered in full, which its stock lists guarantee. Fluid can
     * come up short (stock in the tank, too few empty canisters), and a Repackager would then hold the whole order for good,
     * its items too. An order with fluid in it is closed at the last link that answered; any other order is Create's.
     */
    @Inject(method = "findPackagersForRequest", at = @At("TAIL"), remap = false)
    private static void createevenmorerecipes$closeFluidOrder(UUID network, PackageOrderWithCrafts order,
                                                              @Nullable IdentifiedInventory ignored, String address,
                                                              CallbackInfoReturnable<Multimap<PackagerBlockEntity, PackagingRequest>> cir) {
        if (order.stacks().stream().noneMatch(entry -> FluidStock.is(entry.stack)))
            return;
        // Create shares one flag between all requests of the link it numbered last.
        cir.getReturnValue().values().stream().max(Comparator.comparingInt(PackagingRequest::linkIndex))
            .ifPresent(request -> request.finalLink().setTrue());
    }

    /** Reserved stock is not ordered: the planner gets the order cut down to what is free (see Reservations). */
    @ModifyVariable(method = "findPackagersForRequest", at = @At("HEAD"), argsOnly = true, remap = false)
    private static PackageOrderWithCrafts createevenmorerecipes$holdReserved(PackageOrderWithCrafts order, UUID network) {
        return Reservations.limit(network, order);
    }

    /** A restocking gauge asks here what it can have: what is reserved is not there for it. */
    @Inject(method = "getStockOf", at = @At("RETURN"), cancellable = true, remap = false)
    private static void createevenmorerecipes$freeStock(UUID network, ItemStack stack, @Nullable IdentifiedInventory ignored,
                                                        CallbackInfoReturnable<Integer> cir) {
        if (Reservations.reserved(network, stack) > 0)
            cir.setReturnValue(Math.min(cir.getReturnValueI(),
                Reservations.free(network, stack, LogisticsManager.getSummaryOfNetwork(network, true).getCountOf(stack))));
    }
}
