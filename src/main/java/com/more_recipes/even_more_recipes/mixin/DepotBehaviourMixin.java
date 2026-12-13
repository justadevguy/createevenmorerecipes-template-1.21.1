package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.transport.depot.TierDepotBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;

/** A metal depot pulls an item to its middle faster, so it can be processed or passed on sooner. */
@Mixin(DepotBehaviour.class)
public abstract class DepotBehaviourMixin {

    @WrapMethod(method = "tick(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;)Z", remap = false)
    private boolean createevenmorerecipes$tierSettle(TransportedItemStack item, Operation<Boolean> original) {
        boolean ready = original.call(item);
        if (!(((DepotBehaviour) (Object) this).blockEntity instanceof TierDepotBlockEntity depot))
            return ready;
        float extra = (depot.tier.depotStep() - .25f) / .75f; // the original already moved a quarter of the way
        float diff = .5f - item.beltPosition;
        if (extra > 0 && diff > 1 / 512f) {
            item.beltPosition += diff * extra;
            diff = .5f - item.beltPosition;
        }
        return ready || diff < 1 / 16f;
    }
}
