package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.ICapabilityProvider;

import net.neoforged.neoforge.items.IItemHandler;

@Mixin(ItemVaultBlockEntity.class)
public interface ItemVaultBlockEntityAccessor {
    @Invoker(value = "initCapability", remap = false)
    void createevenmorerecipes$initCapability();

    /** The cached capability of the multiblock (Create's version wrapper), null until {@code initCapability} ran. */
    @Accessor(value = "itemCapability", remap = false)
    ICapabilityProvider<IItemHandler> createevenmorerecipes$itemCapability();
}
