package com.more_recipes.even_more_recipes.postal.cart;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A Powered Rail that also talks to Cart Docks: unpowered it brakes every cart like a Powered Rail; when a Parcel or Freight Cart
 * stops on it, the docks next to the rail work on the cart and then let it roll on by themselves. Powered, it passes and boosts
 * like a Powered Rail (chaining power with other Powered Rails). The comparator reads the cart's fill level.
 */
public class CartStopRailBlock extends PoweredRailBlock {

    public CartStopRailBlock(Properties properties) {
        super(properties, true);
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        if (!level.isClientSide && cart instanceof PostalCartEntity postal && !state.getValue(POWERED))
            postal.onStopRail(pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        AABB box = new AABB(pos.getX() + 0.2, pos.getY(), pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 0.7, pos.getZ() + 0.8);
        List<AbstractMinecart> carts = level.getEntitiesOfClass(AbstractMinecart.class, box, EntitySelector.CONTAINER_ENTITY_SELECTOR);
        return carts.isEmpty() ? 0 : AbstractContainerMenu.getRedstoneSignalFromContainer((Container) carts.get(0));
    }
}
