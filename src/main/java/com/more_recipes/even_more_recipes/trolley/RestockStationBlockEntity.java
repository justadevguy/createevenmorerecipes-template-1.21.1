package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Restock Station: keeps the faced inventory at the amounts of its Order Ticket. What is short is ordered from the
 * ticket's network to the ticket's address; a trolley bringing those goods (loose, or in packages, which it unpacks) is
 * unloaded up to the target and sent on.
 */
public class RestockStationBlockEntity extends OrderStationBlockEntity {

    /** Ticks between two checks of the stock. */
    public static final int CHECK = 100;

    /** The stock at the last check, so that arrivals close open orders. */
    private final List<Integer> lastStock = new ArrayList<>();

    public RestockStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Forgets the stock of the last check (the order lines changed). */
    protected void resetStock() {
        lastStock.clear();
    }

    @Override
    public void setTicket(ItemStack stack) {
        lastStock.clear();
        super.setTicket(stack);
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        String address = TrolleyItem.address(trolley);
        String own = ticketAddress();
        return address.isEmpty() || !own.isEmpty() && PackageItem.matchAddress(address, own);
    }

    @Override
    protected boolean lockAllows(ItemStack trolley, ItemStack cargo) {
        String address = TrolleyItem.cargoAddress(trolley, cargo);
        return !address.isEmpty() && !ticketAddress().isEmpty() && PackageItem.matchAddress(address, ticketAddress());
    }

    /** Whether this cargo is wanted: a ticketed item while the inventory is below its amount, or a package of them. */
    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        IItemHandler inventory = inventory();
        if (inventory == null || level.isClientSide)
            return false;
        TrolleyOrder order = order();
        if (PackageItem.isPackage(cargo))
            return OrderBook.unpackable(cargo, order, ticketAddress());
        TrolleyOrder.Line line = order.line(cargo);
        return line != null && OrderBook.countIn(inventory, cargo) < line.count();
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((level.getGameTime() + worldPosition.asLong()) % CHECK == 0 && !level.hasNeighborSignal(worldPosition))
            check();
    }

    private void check() {
        IItemHandler inventory = inventory();
        TrolleyOrder order = order();
        if (inventory == null || order.lines().isEmpty())
            return;
        book.expire(level);
        List<BigItemStack> wanted = new ArrayList<>();
        for (int i = 0; i < order.lines().size(); i++) {
            TrolleyOrder.Line line = order.lines().get(i);
            int have = OrderBook.countIn(inventory, line.item());
            if (i >= lastStock.size())
                lastStock.add(have);
            else if (have > lastStock.get(i))
                book.arrived(line.item(), have - lastStock.get(i));
            lastStock.set(i, have);
            int shortfall = line.count() - have - book.pending(line.item());
            if (shortfall > 0)
                wanted.add(new BigItemStack(line.item().copyWithCount(1), shortfall));
        }
        if (book.order(level, order, wanted, ticketAddress(), RequestType.RESTOCK))
            notifyChange();
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(held);
        for (int i = 0; i < cargo.size(); i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty() || !unloadAllowed(held, stack))
                continue;
            if (PackageItem.isPackage(stack)) {
                if (!unpack(inventory, stack))
                    continue;
                stack.shrink(1);
                cargo.set(i, stack);
            } else {
                int room = order().line(stack).count() - OrderBook.countIn(inventory, stack);
                int count = Math.min(room, stack.getCount());
                ItemStack left = ItemHandlerHelper.insertItem(inventory, stack.copyWithCount(count), false);
                int put = count - left.getCount();
                if (put <= 0)
                    continue;
                stack.shrink(put);
                cargo.set(i, stack);
            }
            TrolleyItem.setCargo(held, cargo);
            moved++;
            notifyChange();
            return;
        }
        dispatch();
    }

    /** Puts a package's contents into the inventory, only when each stack fits. */
    private boolean unpack(IItemHandler inventory, ItemStack box) {
        ItemStackHandler contents = PackageItem.getContents(box);
        for (int i = 0; i < contents.getSlots(); i++)
            if (!ItemHandlerHelper.insertItem(inventory, contents.getStackInSlot(i), true).isEmpty())
                return false;
        for (int i = 0; i < contents.getSlots(); i++) {
            ItemStack left = ItemHandlerHelper.insertItem(inventory, contents.getStackInSlot(i).copy(), false);
            if (!left.isEmpty())
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, left);
        }
        return true;
    }

    @Override
    public List<OpenLine> openLines() {
        List<OpenLine> lines = new ArrayList<>();
        for (TrolleyOrder.Line line : order().lines())
            if (book.pending(line.item()) > 0)
                lines.add(new OpenLine(line.item(), book.pending(line.item()), ticketAddress()));
        return lines;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putIntArray("Stock", lastStock.stream().mapToInt(Integer::intValue).toArray());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        lastStock.clear();
        for (int count : tag.getIntArray("Stock"))
            lastStock.add(count);
    }
}
