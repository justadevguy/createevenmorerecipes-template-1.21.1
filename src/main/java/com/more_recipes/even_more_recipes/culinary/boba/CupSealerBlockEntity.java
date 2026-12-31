package com.more_recipes.even_more_recipes.culinary.boba;

import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Puts a Cup Lid on a Milk Tea (2 seconds at 32 RPM; a comparator reads the fullest slot group). */
public class CupSealerBlockEntity extends KineticDevice {

    public CupSealerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        ItemStackHandler cups = parts.inputSlots("cups", 4, stack -> stack.is(Boba.MILK_TEA.get()));
        ItemStackHandler lids = parts.inputSlots("lids", 1, stack -> stack.is(Boba.CUP_LID_TAG));
        ItemStackHandler out = parts.outputSlots("sealed", 4);
        parts.cycle(40).perRpm(32)
            .when(() -> first(cups) >= 0 && !lids.getStackInSlot(0).isEmpty())
            .room(() -> ItemHandlerHelper.insertItemStacked(out, MilkTeaItem.seal(cups.getStackInSlot(first(cups))), true).isEmpty())
            .then(() -> {
                ItemStack open = cups.extractItem(first(cups), 1, false);
                lids.extractItem(0, 1, false);
                ItemHandlerHelper.insertItemStacked(out, MilkTeaItem.seal(open), false);
            });
    }

    private static int first(ItemStackHandler cups) {
        for (int i = 0; i < cups.getSlots(); i++)
            if (!cups.getStackInSlot(i).isEmpty())
                return i;
        return -1;
    }
}
