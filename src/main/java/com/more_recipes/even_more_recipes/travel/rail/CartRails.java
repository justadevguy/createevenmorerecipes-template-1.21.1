package com.more_recipes.even_more_recipes.travel.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** Finds the inventories the Cart Dispenser and Cart Catcher Rails work with: below the rail or beside it. */
final class CartRails {

    private static final Direction[] SIDES =
        {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private CartRails() {}

    interface Visitor {
        boolean visit(IItemHandler handler);
    }

    static boolean forInventory(Level level, BlockPos pos, Visitor visitor) {
        for (Direction side : SIDES) {
            IItemHandler handler =
                level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
            if (handler != null && visitor.visit(handler))
                return true;
        }
        return false;
    }
}
