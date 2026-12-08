package com.more_recipes.even_more_recipes.fluids.steelb;

import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/** What a click does on a chemistry machine: a catalyst goes into its slot; an empty hand takes the output buffer (sneaking: the catalyst). */
public final class ChemInteraction {

    private ChemInteraction() {}

    /** Server side. Returns PASS_TO_DEFAULT_BLOCK_INTERACTION if the click did nothing. */
    public static ItemInteractionResult use(ChemCore core, ItemStack stack, Player player) {
        if (!stack.isEmpty()) {
            if (core.catalystInv.getSlots() == 0 || !core.catalystInv.isItemValid(0, stack))
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            ItemStack rest = core.catalystInv.insertItem(0, stack.copyWithCount(1), false);
            if (!rest.isEmpty())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
            return ItemInteractionResult.SUCCESS;
        }
        if (!player.isShiftKeyDown() && takeAll(core.outputInv, player))
            return ItemInteractionResult.SUCCESS;
        if (takeAll(core.catalystInv, player))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }
}
