package com.more_recipes.even_more_recipes.compressed_kinetics.deployer;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.mixin.DeployerBlockEntityAccessor;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's deployer, {@value #SPEED_MULTIPLIER}x faster. On a belt or depot it applies its held item to the whole
 * stack at once (BeltDeployerCallbacksMixin sends Create's one-item activate here), as far as the held item lasts.
 */
public class CompressedDeployerBlockEntity extends DeployerBlockEntity {

    public static final int SPEED_MULTIPLIER = 2;

    public CompressedDeployerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the item handler for its own block entity type only. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<CompressedDeployerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> {
            DeployerBlockEntityAccessor accessor = (DeployerBlockEntityAccessor) be;
            if (accessor.createevenmorerecipes$getInvHandler() == null)
                accessor.createevenmorerecipes$initHandler();
            return accessor.createevenmorerecipes$getInvHandler();
        });
    }

    @Override
    protected int getTimerSpeed() {
        return super.getTimerSpeed() * SPEED_MULTIPLIER;
    }

    /** Create's version returns zero unless the block is its own deployer, which stops the hand from reaching. */
    @Override
    protected Vec3 getMovementVector() {
        return Vec3.atLowerCornerOf(getBlockState().getValue(DirectionalKineticBlock.FACING).getNormal());
    }

    /** Create's BeltDeployerCallbacks.activate, for as many items of the stack as the held item allows. */
    public void activateBulk(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                             Recipe<?> recipe) {
        DeployerFakePlayer player = getPlayer();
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

        award(AllAdvancements.DEPLOYER);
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

        BlockPos pos = getBlockPos();
        if (player.getMainHandItem().isEmpty())
            level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, .25f, 1);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .25f, .75f);
        if (recipe instanceof SandPaperPolishingRecipe)
            AllSoundEvents.SANDING_SHORT.playOnServer(level, pos, .35f, 1f);
        notifyUpdate();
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
