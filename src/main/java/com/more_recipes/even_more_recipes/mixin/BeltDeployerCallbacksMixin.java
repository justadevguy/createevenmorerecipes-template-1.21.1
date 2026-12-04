package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.deployer.BulkDeploying;
import com.more_recipes.even_more_recipes.parallel.deployer.ParallelDeployerBlockEntity;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedDeploying;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedPackageRecipe;
import com.more_recipes.even_more_recipes.tacz.AmmoLoading;
import com.more_recipes.even_more_recipes.tacz.AmmoLoadingRecipe;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.BeltDeployerCallbacks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Deploying onto an item on a belt or Depot:
 * - a Deployer holding TaCZ ammo loads it into the gun or Ammo Box below (see AmmoLoading),
 * - a Routed (or Compressed Parallel) Deployer opens a package its lane's route accepts, deploys onto the contents
 *   and repacks them (see RoutedDeploying; the lane being asked about is recorded around the callbacks),
 * - a compressed deployer (Compressed or Compressed Parallel, see CompressedMachine) applies its item to the whole
 *   stack instead of one item. A Parallel Deployer's side lanes reach this through its side parts, with the master.
 */
@Mixin(BeltDeployerCallbacks.class)
public abstract class BeltDeployerCallbacksMixin {

    @WrapMethod(method = "activate", remap = false)
    private static void createevenmorerecipes$bulkActivate(TransportedItemStack transported,
                                                          TransportedItemStackHandlerBehaviour handler,
                                                          DeployerBlockEntity blockEntity, Recipe<?> recipe,
                                                          Operation<Void> original) {
        if (recipe instanceof AmmoLoadingRecipe)
            createevenmorerecipes$loadAmmo(transported, handler, blockEntity);
        else if (recipe instanceof RoutedPackageRecipe && blockEntity instanceof ParallelDeployerBlockEntity deployer)
            RoutedDeploying.activate(transported, handler, deployer);
        else if (CompressedMachine.isCompressed(blockEntity))
            BulkDeploying.activate(blockEntity, transported, handler, recipe);
        else
            original.call(transported, handler, blockEntity, recipe);
    }

    /** Records which belt or depot the callback is about, for the Routed Deployer's recipe search (RoutedDeploying). */
    @WrapMethod(method = "onItemReceived", remap = false)
    private static ProcessingResult createevenmorerecipes$laneOnReceive(TransportedItemStack s,
                                                                      TransportedItemStackHandlerBehaviour i,
                                                                      DeployerBlockEntity blockEntity,
                                                                      Operation<ProcessingResult> original) {
        RoutedDeploying.lane = i.getPos();
        try {
            return original.call(s, i, blockEntity);
        } finally {
            RoutedDeploying.lane = null;
        }
    }

    @WrapMethod(method = "whenItemHeld", remap = false)
    private static ProcessingResult createevenmorerecipes$laneWhenHeld(TransportedItemStack s,
                                                                     TransportedItemStackHandlerBehaviour i,
                                                                     DeployerBlockEntity blockEntity,
                                                                     Operation<ProcessingResult> original) {
        RoutedDeploying.lane = i.getPos();
        try {
            return original.call(s, i, blockEntity);
        } finally {
            RoutedDeploying.lane = null;
        }
    }

    /** Loads the held ammo into one item (gun or Ammo Box), the same way Create applies a deploying recipe. */
    @Unique
    private static void createevenmorerecipes$loadAmmo(TransportedItemStack transported,
                                                     TransportedItemStackHandlerBehaviour handler,
                                                     DeployerBlockEntity blockEntity) {
        ItemStack held = blockEntity.getPlayer().getMainHandItem();
        TransportedItemStack loaded = transported.copy();
        loaded.stack = transported.stack.copyWithCount(1);
        if (AmmoLoading.load(loaded.stack, held, false) <= 0)
            return;

        TransportedItemStack left = transported.copy();
        left.stack.shrink(1);
        transported.clearFanProcessingData();
        handler.handleProcessingOnItem(transported, TransportedResult.convertToAndLeaveHeld(List.of(loaded), left));

        blockEntity.getLevel().playSound(null, blockEntity.getBlockPos(), SoundEvents.ARMOR_EQUIP_IRON.value(),
            SoundSource.BLOCKS, .5f, 1.2f);
        blockEntity.notifyUpdate();
    }
}
