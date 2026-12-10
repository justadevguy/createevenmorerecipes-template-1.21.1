package com.more_recipes.even_more_recipes.maintenance.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A handheld Maintenance tool used on a machine before the machine's own {@code useItemOn} (the HIGH-priority click
 * listener in {@code Maintenance}). PASS lets the click go on as usual.
 */
public interface MachineTool {
    InteractionResult useOnMachine(Level level, BlockPos pos, ItemStack stack, Player player);
}
