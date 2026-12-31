package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Freight Buffer's store: every 8 ticks it takes one stack from a container minecart in front of it. */
public class FreightBufferBlockEntity extends BaseContainerBlockEntity {

    private static final int SIZE = 54;

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    public FreightBufferBlockEntity(BlockPos pos, BlockState state) {
        super(WeatheringSteel.FREIGHT_BUFFER_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FreightBufferBlockEntity buffer) {
        if ((level.getGameTime() + pos.asLong()) % 8 != 0 || level.hasNeighborSignal(pos))
            return;
        BlockPos front = pos.relative(state.getValue(FreightBufferBlock.FACING));
        // Minecarts are in global coordinates, also when the buffer rides a Sable sub-level.
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(front));
        for (AbstractMinecartContainer cart : level.getEntitiesOfClass(AbstractMinecartContainer.class,
                AABB.ofSize(centre, 1, 1, 1))) {
            for (int slot = 0; slot < cart.getContainerSize(); slot++) {
                ItemStack stack = cart.getItem(slot);
                if (stack.isEmpty())
                    continue;
                ItemStack left = HopperBlockEntity.addItem(cart, buffer, stack.copy(), null);
                if (left.getCount() < stack.getCount()) {
                    cart.setItem(slot, left);
                    cart.setChanged();
                    return;
                }
            }
        }
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.sixRows(id, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }
}
