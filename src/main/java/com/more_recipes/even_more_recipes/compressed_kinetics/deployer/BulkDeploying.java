package com.more_recipes.even_more_recipes.compressed_kinetics.deployer;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/**
 * Compressed deploying onto a belt or depot: Create's {@code BeltDeployerCallbacks.activate}, for as many items of the
 * stack as the held item allows. {@code BeltDeployerCallbacksMixin} sends every compressed deployer's (see
 * {@link com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine}) belt deploys here.
 */
public final class BulkDeploying {

    private BulkDeploying() {}

    public static void activate(DeployerBlockEntity deployer, TransportedItemStack transported,
                                TransportedItemStackHandlerBehaviour handler, Recipe<?> recipe) {
        Level level = deployer.getLevel();
        DeployerFakePlayer player = deployer.getPlayer();
        ItemStack held = player.getMainHandItem();
        boolean keepHeld = recipe instanceof ItemApplicationRecipe application && application.shouldKeepHeldItem();

        int count = transported.stack.getCount();
        if (!keepHeld) {
            if (held.getMaxDamage() > 0)
                count = Math.min(count, held.getMaxDamage() - held.getDamageValue());
            else
                count = Math.min(count, held.getCount());
        }
        count = Math.max(1, count);

        List<TransportedItemStack> results = new ArrayList<>();
        for (ItemStack stack : RecipeApplier.applyRecipeOn(level, transported.stack.copyWithCount(count), recipe, true)) {
            TransportedItemStack copy = transported.copy();
            copy.stack = stack;
            copy.locked = false;
            copy.angle = BeltHelper.isItemUpright(stack) ? 180 : Create.RANDOM.nextInt(360);
            results.add(copy);
        }

        deployer.award(AllAdvancements.DEPLOYER);
        transported.clearFanProcessingData();
        TransportedItemStack left = transported.copy();
        left.stack.shrink(count);

        TransportedResult result;
        if (results.isEmpty())
            result = left.stack.isEmpty() ? TransportedResult.removeItem() : TransportedResult.convertTo(left);
        else
            result = left.stack.isEmpty() ? TransportedResult.convertTo(results)
                : TransportedResult.convertToAndLeaveHeld(results, left);
        handler.handleProcessingOnItem(transported, result);

        if (!keepHeld)
            useUpHeldItem(player, count);

        BlockPos pos = deployer.getBlockPos();
        if (player.getMainHandItem().isEmpty())
            level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, .25f, 1);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .25f, .75f);
        if (recipe instanceof SandPaperPolishingRecipe)
            AllSoundEvents.SANDING_SHORT.playOnServer(level, pos, .35f, 1f);
        deployer.notifyUpdate();
    }

    /** Create's per-item use of the held item (damage, or shrink and keep the crafting remainder), times count. */
    private static void useUpHeldItem(DeployerFakePlayer player, int count) {
        for (int i = 0; i < count; i++) {
            ItemStack held = player.getMainHandItem();
            if (held.isEmpty())
                return;
            if (held.getMaxDamage() > 0) {
                held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                continue;
            }
            ItemStack leftover = held.getCraftingRemainingItem();
            held.shrink(1);
            if (held.isEmpty())
                player.setItemInHand(InteractionHand.MAIN_HAND, leftover);
            else if (!player.getInventory().add(leftover))
                player.drop(leftover, false);
        }
    }
}
