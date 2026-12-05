package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.client.TripHammerClient;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltRenderer;

import net.minecraft.client.renderer.MultiBufferSource;

/** Draws a Trip Anvil built into a belt segment (the belt renderer runs with Flywheel on and off: it draws items). */
@Mixin(BeltRenderer.class)
public abstract class TripAnvilBeltRendererMixin {

    @Inject(method = "renderSafe(Lcom/simibubi/create/content/kinetics/belt/BeltBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$renderTripAnvil(BeltBlockEntity be, float partialTicks, PoseStack ms,
                                                       MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        TripHammerClient.renderBeltAnvil(be, ms, buffer, light);
    }
}
