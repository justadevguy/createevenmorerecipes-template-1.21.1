package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

/** The item an item drain is holding (package-private in Create); used by the Compressed Item Drain. */
@Mixin(ItemDrainBlockEntity.class)
public interface ItemDrainBlockEntityAccessor {

    @Accessor(value = "heldItem", remap = false)
    TransportedItemStack createevenmorerecipes$getHeldItem();

    @Accessor(value = "heldItem", remap = false)
    void createevenmorerecipes$setHeldItem(TransportedItemStack heldItem);
}
