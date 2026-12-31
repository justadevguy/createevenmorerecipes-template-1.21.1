package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** Vanilla kicks a player who floats too long; a thrusting jetpack resets the count. */
@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerAccessor {

    @Accessor(value = "aboveGroundTickCount", remap = false)
    void createevenmorerecipes$setAboveGroundTickCount(int ticks);
}
