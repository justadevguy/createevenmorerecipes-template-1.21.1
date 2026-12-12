package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.logistics.depot.DepotBehaviour;

import net.neoforged.neoforge.items.ItemStackHandler;

@Mixin(DepotBehaviour.class)
public interface DepotBehaviourAccessor {
    @Accessor(value = "processingOutputBuffer", remap = false)
    ItemStackHandler createevenmorerecipes$outputBuffer();

    @Mutable
    @Accessor(value = "processingOutputBuffer", remap = false)
    void createevenmorerecipes$setOutputBuffer(ItemStackHandler handler);
}
