package com.more_recipes.even_more_recipes.postal.cart;

import javax.annotation.Nullable;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Holds the dock's address and does the work on the cart it was handed on arrival (one package per step, only while a cart is there). */
public class CartDockBlockEntity extends BlockEntity {

    private static final int RETRIES = 3;

    private String address = "";
    @Nullable
    private PostalCartEntity cart;
    private int idle;

    public CartDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String address() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
        setChanged();
    }

    /** A cart stopped on the rail in front: start working on it. */
    public void start(PostalCartEntity cart) {
        this.cart = cart;
        idle = 0;
        if (level != null)
            level.scheduleTick(worldPosition, getBlockState().getBlock(), CartDockBlock.STEP);
    }

    /** One scheduled step: move one package, or give up after a few empty tries. */
    public void step() {
        if (level == null || cart == null)
            return;
        Direction front = getBlockState().getValue(CartDockBlock.FACING);
        if (cart.isRemoved() || !cart.isHeldAt(worldPosition.relative(front))) {
            cart = null;
            return;
        }
        boolean moved = getBlockState().getValue(CartDockBlock.LOAD) ? loadOne(front) : unloadOne(front);
        if (moved) {
            idle = 0;
            cart.dockTouch();
            cart.setChanged();
        } else if (++idle > RETRIES) {
            cart = null;
            return;
        }
        level.scheduleTick(worldPosition, getBlockState().getBlock(), CartDockBlock.STEP);
    }

    private boolean wants(ItemStack stack) {
        return PackageItem.isPackage(stack) && (address.isBlank() || PackageItem.matchAddress(stack, address));
    }

    @Nullable
    private IItemHandler behind(Direction front) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(front.getOpposite()), front);
    }

    private boolean unloadOne(Direction front) {
        IItemHandler target = behind(front);
        if (target == null)
            return false;
        for (int i = 0; i < cart.getContainerSize(); i++) {
            ItemStack stack = cart.getItem(i);
            if (wants(stack) && ItemHandlerHelper.insertItemStacked(target, stack, true).isEmpty()) {
                ItemHandlerHelper.insertItemStacked(target, stack.copy(), false);
                cart.setItem(i, ItemStack.EMPTY);
                return true;
            }
        }
        return false;
    }

    private boolean loadOne(Direction front) {
        IItemHandler source = behind(front);
        int free = cart.firstEmptySlot();
        if (source == null || free < 0)
            return false;
        for (int s = 0; s < source.getSlots(); s++) {
            if (wants(source.getStackInSlot(s)) && !source.extractItem(s, 1, true).isEmpty()) {
                cart.setItem(free, source.extractItem(s, 1, false));
                return true;
            }
        }
        return false;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        address = tag.getString("Address");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Address", address);
    }
}
