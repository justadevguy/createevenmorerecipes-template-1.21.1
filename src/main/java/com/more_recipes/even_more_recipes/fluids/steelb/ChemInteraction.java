package com.more_recipes.even_more_recipes.fluids.steelb;

import com.more_recipes.even_more_recipes.util.ItemStackLists;

import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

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
        if (!player.isShiftKeyDown() && ItemStackLists.takeAll(core.outputInv, player))
            return ItemInteractionResult.SUCCESS;
        if (ItemStackLists.takeAll(core.catalystInv, player))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
