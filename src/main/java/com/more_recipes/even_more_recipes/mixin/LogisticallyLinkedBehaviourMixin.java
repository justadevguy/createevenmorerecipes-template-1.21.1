package com.more_recipes.even_more_recipes.mixin;

import java.util.Comparator;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logistics2.link.LinkRanking;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;

/** Priority Link and Reserve Link: the network's links are sorted by rank first (see LinkRanking). */
@Mixin(LogisticallyLinkedBehaviour.class)
public abstract class LogisticallyLinkedBehaviourMixin {

    @WrapOperation(method = "getAllPresent(Ljava/util/UUID;ZZ)Ljava/util/Collection;", at = @At(value = "INVOKE",
        target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"), remap = false)
    private static Stream<LogisticallyLinkedBehaviour> createevenmorerecipes$rank(Stream<LogisticallyLinkedBehaviour> stream,
                                                                                Comparator<LogisticallyLinkedBehaviour> create,
                                                                                Operation<Stream<LogisticallyLinkedBehaviour>> original) {
        return original.call(stream, LinkRanking.comparator(create));
    }
}
