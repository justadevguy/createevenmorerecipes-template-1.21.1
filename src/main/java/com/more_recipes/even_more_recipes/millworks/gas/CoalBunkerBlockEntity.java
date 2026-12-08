package com.more_recipes.even_more_recipes.millworks.gas;

import com.more_recipes.even_more_recipes.mixin.BlazeBurnerBlockEntityInvoker;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** 27 slots that take only furnace fuel (a vanilla chest screen); every {@link #INTERVAL} ticks one item goes into the handler below. */
public class CoalBunkerBlockEntity extends RandomizableContainerBlockEntity {

    public static final int SLOTS = 27;
    public static final int INTERVAL = 20;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final IItemHandler handler = new InvWrapper(this);
    private final int offset;

    public CoalBunkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        offset = Math.floorMod(pos.hashCode(), INTERVAL);
    }

    public IItemHandler itemHandler() {
        return handler;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return BrazierBlockEntity.isFuel(stack);
    }

    public void serverTick() {
        if (level == null || level.getGameTime() % INTERVAL != offset)
            return;
        int slot = -1;
        for (int i = 0; i < SLOTS; i++)
            if (!items.get(i).isEmpty()) {
                slot = i;
                break;
            }
        if (slot < 0)
            return;
        ItemStack one = items.get(slot).copyWithCount(1);
        // Create's Blaze Burner has no item handler: feed it the way Create's own fuel insertion does
        if (level.getBlockEntity(worldPosition.below()) instanceof BlazeBurnerBlockEntity burner) {
            BlazeBurnerBlockEntityInvoker invoker = (BlazeBurnerBlockEntityInvoker) burner;
            if (invoker.createevenmorerecipes$tryUpdateFuel(one, false, true)) {
                invoker.createevenmorerecipes$tryUpdateFuel(one, false, false);
                removeItem(slot, 1);
            }
            return;
        }
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);
        if (target == null)
            return;
        if (!ItemHandlerHelper.insertItem(target, one, true).isEmpty())
            return;
        ItemHandlerHelper.insertItem(target, one, false);
        removeItem(slot, 1);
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
        return Component.translatable("container.createevenmorerecipes.coal_bunker");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.threeRows(id, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }
}
