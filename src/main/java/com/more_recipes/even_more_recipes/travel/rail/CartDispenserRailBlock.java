package com.more_recipes.even_more_recipes.travel.rail;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.AABB;

/** On a redstone pulse puts a vanilla minecart from an inventory beside or below it onto itself, if it is free. */
public class CartDispenserRailBlock extends StraightRailBlock {

    public static final MapCodec<CartDispenserRailBlock> CODEC = simpleCodec(CartDispenserRailBlock::new);

    public CartDispenserRailBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return CODEC;
    }

    private static AbstractMinecart.Type typeOf(Item item) {
        if (item == Items.MINECART)
            return AbstractMinecart.Type.RIDEABLE;
        if (item == Items.CHEST_MINECART)
            return AbstractMinecart.Type.CHEST;
        if (item == Items.HOPPER_MINECART)
            return AbstractMinecart.Type.HOPPER;
        if (item == Items.FURNACE_MINECART)
            return AbstractMinecart.Type.FURNACE;
        if (item == Items.TNT_MINECART)
            return AbstractMinecart.Type.TNT;
        return null;
    }

    @Override
    protected void onPowered(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)
            || !level.getEntitiesOfClass(AbstractMinecart.class, new AABB(pos)).isEmpty())
            return;
        CartRails.forInventory(level, pos, handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                AbstractMinecart.Type type = typeOf(handler.getStackInSlot(slot).getItem());
                if (type == null)
                    continue;
                ItemStack taken = handler.extractItem(slot, 1, false);
                if (taken.isEmpty())
                    continue;
                server.addFreshEntity(AbstractMinecart.createMinecart(server, pos.getX() + 0.5, pos.getY() + 0.0625,
                    pos.getZ() + 0.5, type, taken, null));
                return true;
            }
            return false;
        });
    }
}
