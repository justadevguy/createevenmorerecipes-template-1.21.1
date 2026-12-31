package com.more_recipes.even_more_recipes.util.device;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** What a click on a device block does: a bucket fills or empties its tanks, an item goes into the inputs, a hand takes the outputs. */
final class DeviceClicks {
    private DeviceClicks() {}

    static ItemInteractionResult insert(Device device, ItemStack stack, Level level, Player player,
                                        InteractionHand hand) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        IFluidHandler fluids = device.parts().fluids();
        if (fluids != null && FluidUtil.interactWithFluidHandler(player, hand, fluids))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        IItemHandler items = device.parts().items();
        if (items != null) {
            ItemStack left = ItemHandlerHelper.insertItem(items, stack.copy(), level.isClientSide);
            if (left.getCount() < stack.getCount()) {
                if (!level.isClientSide)
                    player.setItemInHand(hand, left);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    static InteractionResult take(Device device, Level level, Player player) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        return device.parts().takeOutputs(player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
}
