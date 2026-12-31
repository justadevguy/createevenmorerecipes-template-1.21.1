package com.more_recipes.even_more_recipes.trades.water;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/**
 * Moves up to {@link #ITEMS} items every {@link #INTERVAL} ticks between a chest / hopper minecart on the rail in front and the
 * inventory behind. One small entity query per interval (a redstone signal pauses the moving, not the comparator reading); the cart's position goes
 * through {@link SableCompat} so a station on a sub-level still finds a cart on its rail. The constants are quoted in lang, JEI and the guide.
 */
public class MinecartStationBlockEntity extends BlockEntity {

    public static final int INTERVAL = 8;
    public static final int ITEMS = 8;

    private int cooldown;
    private int signal;

    public MinecartStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 0 to 15: how full the cart on the rail is (the comparator output). */
    public int signal() {
        return signal;
    }

    public void tick() {
        if (level == null || --cooldown > 0)
            return;
        cooldown = INTERVAL;
        BlockState state = getBlockState();
        Direction facing = state.getValue(MinecartStationBlock.FACING);
        AbstractMinecartContainer cart = findCart(worldPosition.relative(facing));
        int next = 0;
        if (cart != null) {
            if (!level.hasNeighborSignal(worldPosition)) {
                IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing.getOpposite()), facing);
                if (inventory != null) {
                    IItemHandler cartItems = new InvWrapper(cart);
                    if (state.getValue(MinecartStationBlock.UNLOAD))
                        move(cartItems, inventory);
                    else
                        move(inventory, cartItems);
                }
            }
            next = AbstractContainerMenu.getRedstoneSignalFromContainer(cart);
        }
        if (next != signal) {
            signal = next;
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    private AbstractMinecartContainer findCart(BlockPos rail) {
        Vec3 c = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(rail));
        List<AbstractMinecartContainer> carts = level.getEntitiesOfClass(AbstractMinecartContainer.class,
            new AABB(c.x - 0.6, c.y - 0.5, c.z - 0.6, c.x + 0.6, c.y + 1.0, c.z + 0.6), cart -> !cart.isRemoved());
        return carts.isEmpty() ? null : carts.get(0);
    }

    /** Up to {@link #ITEMS} items from one handler into the other. */
    private static void move(IItemHandler from, IItemHandler to) {
        int moved = 0;
        for (int slot = 0; slot < from.getSlots() && moved < ITEMS; slot++) {
            ItemStack probe = from.extractItem(slot, ITEMS - moved, true);
            if (probe.isEmpty())
                continue;
            int fits = probe.getCount() - ItemHandlerHelper.insertItemStacked(to, probe, true).getCount();
            if (fits <= 0)
                continue;
            ItemStack taken = from.extractItem(slot, fits, false);
            ItemStack left = ItemHandlerHelper.insertItemStacked(to, taken, false);
            moved += taken.getCount() - left.getCount();
            if (!left.isEmpty())
                from.insertItem(slot, left, false);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        signal = tag.getInt("Signal");
    }
}
