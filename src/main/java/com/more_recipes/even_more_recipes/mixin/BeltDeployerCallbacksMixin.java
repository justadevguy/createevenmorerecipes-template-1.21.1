package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.compressed_kinetics.deployer.CompressedDeployerBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.BeltDeployerCallbacks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.world.item.crafting.Recipe;

/** A Compressed Deployer applies its item to the whole stack on the belt instead of one item. */
@Mixin(BeltDeployerCallbacks.class)
public abstract class BeltDeployerCallbacksMixin {

    @WrapMethod(method = "activate", remap = false)
    private static void createevenmorerecipes$bulkActivate(TransportedItemStack transported,
                                                          TransportedItemStackHandlerBehaviour handler,
                                                          DeployerBlockEntity blockEntity, Recipe<?> recipe,
                                                          Operation<Void> original) {
        if (blockEntity instanceof CompressedDeployerBlockEntity compressed)
            compressed.activateBulk(transported, handler, recipe);
        else
            original.call(transported, handler, blockEntity, recipe);
    }
}
