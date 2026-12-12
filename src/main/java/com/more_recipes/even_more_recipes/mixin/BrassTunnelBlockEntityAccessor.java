package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;

import net.neoforged.neoforge.items.IItemHandler;

/** The tunnel's item capability, which Create registers only for its own tunnel type. */
@Mixin(BrassTunnelBlockEntity.class)
public interface BrassTunnelBlockEntityAccessor {

    @Accessor(value = "tunnelCapability", remap = false)
    IItemHandler createevenmorerecipes$tunnelCapability();
}
