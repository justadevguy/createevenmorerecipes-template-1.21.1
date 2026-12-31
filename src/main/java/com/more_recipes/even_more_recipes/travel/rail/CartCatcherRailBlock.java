package com.more_recipes.even_more_recipes.travel.rail;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Takes passing carts off the track into an inventory beside or below it, putting the rider down. A cart that still carries
 * items, or has nowhere to go, is held on the rail instead. A redstone signal lets carts pass.
 */
public class CartCatcherRailBlock extends StraightRailBlock {

    public static final MapCodec<CartCatcherRailBlock> CODEC = simpleCodec(CartCatcherRailBlock::new);

    public CartCatcherRailBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return CODEC;
    }

    @Override
    public void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        if (level.isClientSide || state.getValue(POWERED) || cart.isRemoved())
            return;
        ItemStack item = cart.getPickResult();
        // A mounted contraption rides the cart: ejecting it would tear the contraption off, so such a cart is held.
        boolean loaded = cart instanceof Container container && !container.isEmpty()
            || cart.getPassengers().stream().anyMatch(e -> !(e instanceof LivingEntity));
        boolean caught = !loaded && !item.isEmpty() && CartRails.forInventory(level, pos, handler -> {
            if (!ItemHandlerHelper.insertItemStacked(handler, item, true).isEmpty())
                return false;
            ItemHandlerHelper.insertItemStacked(handler, item, false);
            return true;
        });
        if (caught) {
            cart.ejectPassengers();
            cart.discard();
        } else {
            hold(pos, cart);
        }
    }
}
