package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Reinforced Chain links are drawn with the Reinforced Chain texture. */
@Mixin(ChainConveyorRenderer.class)
public abstract class ChainConveyorRendererMixin {

    @Unique
    private static final ResourceLocation createevenmorerecipes$REINFORCED =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/block/reinforced_chain.png");

    /** Rendering is single-threaded; set around each link's {@code renderChain} call. */
    @Unique
    private static boolean createevenmorerecipes$reinforcedLink;

    @WrapOperation(method = "renderChains", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRenderer;renderChain(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;FFIIZ)V"),
        remap = false)
    private void createevenmorerecipes$markLink(PoseStack ms, MultiBufferSource buffer, float animation, float length,
                                               int light1, int light2, boolean far, Operation<Void> original,
                                               @Local(argsOnly = true) ChainConveyorBlockEntity be,
                                               @Local(name = "blockPos") BlockPos connection) {
        createevenmorerecipes$reinforcedLink = ReinforcedChains.isReinforced(be, connection);
        original.call(ms, buffer, animation, length, light1, light2, far);
        createevenmorerecipes$reinforcedLink = false;
    }

    @ModifyArg(method = "renderChain", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/foundation/render/RenderTypes;chain(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"),
        remap = false)
    private static ResourceLocation createevenmorerecipes$texture(ResourceLocation texture) {
        return createevenmorerecipes$reinforcedLink ? createevenmorerecipes$REINFORCED : texture;
    }
}
