package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

@Mixin(ItemVaultBlockEntity.class)
public interface ItemVaultBlockEntityAccessor {
    @Invoker(value = "initCapability", remap = false)
    void createevenmorerecipes$initCapability();
}
