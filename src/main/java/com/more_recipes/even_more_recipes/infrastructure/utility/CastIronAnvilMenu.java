package com.more_recipes.even_more_recipes.infrastructure.utility;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * The Cast Iron Anvil's menu: vanilla's {@link AnvilMenu} (so the client still opens the vanilla screen, its menu type
 * is {@code MenuType.ANVIL}) with the repair cost lowered by one level (minimum 1) and without the chance to damage
 * the anvil when a result is taken.
 */
public class CastIronAnvilMenu extends AnvilMenu {

    public CastIronAnvilMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(containerId, inventory, access);
    }

    @Override
    public void createResult() {
        super.createResult();
        int cost = getCost();
        if (cost > 1 && !resultSlots.getItem(0).isEmpty())
            setMaximumCost(cost - 1);
    }

    /** Vanilla's {@code onTake} without the damage roll. */
    @Override
    protected void onTake(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild)
            player.giveExperienceLevels(-getCost());
        CommonHooks.onAnvilRepair(player, stack, inputSlots.getItem(0), inputSlots.getItem(1));

        inputSlots.setItem(0, ItemStack.EMPTY);
        if (repairItemCountCost > 0) {
            ItemStack material = inputSlots.getItem(1);
            if (!material.isEmpty() && material.getCount() > repairItemCountCost) {
                material.shrink(repairItemCountCost);
                inputSlots.setItem(1, material);
            } else
                inputSlots.setItem(1, ItemStack.EMPTY);
        } else
            inputSlots.setItem(1, ItemStack.EMPTY);

        setMaximumCost(0);
        access.execute((level, pos) -> level.levelEvent(1030, pos, 0));
    }
}
