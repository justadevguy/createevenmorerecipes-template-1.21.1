package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Stock Loading Station: a Load station that fills a trolley with exactly its Order Ticket. Goods not in the faced
 * inventory are ordered from the ticket's network (to the ticket's address); packages that arrive are unpacked straight
 * into the trolley. It leaves when the ticket is complete, or when nothing more is coming.
 */
public class StockStationBlockEntity extends OrderStationBlockEntity {

    /** Working rounds with nothing to load and nothing on order before a partly filled trolley leaves. */
    public static final int PATIENCE = 60;
    /** Rounds between two orders. */
    public static final int ORDER_ROUNDS = 10;

    private int orderWait;

    public StockStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** How many of the line the trolley still needs. */
    private int missing(ItemStack trolley, TrolleyOrder.Line line) {
        int have = 0;
        if (!trolley.isEmpty())
            for (ItemStack stack : TrolleyItem.cargo(trolley))
                if (ItemStack.isSameItemSameComponents(stack, line.item()))
                    have += stack.getCount();
        return Math.max(0, line.count() - have);
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        int route = routeCheck(stack);
        if (route > 0)
            return super.acceptedCount(stack);
        if (route < 0 || !(stack.getItem() instanceof TrolleyItem) || TankerTrolleyItem.is(stack) || holdsTrolley() || isReserved()
            || order().lines().isEmpty() || order().network().isEmpty() || inventory() == null || !TrolleyItem.isEmpty(stack))
            return 0;
        for (TrolleyOrder.Line line : order().lines())
            if (TrolleyItem.mayCarry(level, stack, line.item()))
                return 1;
        return 0;
    }

    @Override
    protected boolean returnsWhenIdle() {
        return false;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null || TankerTrolleyItem.is(held))
            return;
        book.expire(level);
        TrolleyOrder order = order();
        boolean moved = false;
        for (int i = 0; i < stacksPerRound() && loadOrdered(inventory, order); i++)
            moved = true;
        boolean done = !order.lines().isEmpty();
        List<BigItemStack> wanted = new ArrayList<>();
        for (TrolleyOrder.Line line : order.lines()) {
            int missing = missing(held, line);
            if (missing <= 0 || !TrolleyItem.mayCarry(level, held, line.item()))
                continue;
            done = false;
            int shortfall = missing - OrderBook.countIn(inventory, line.item()) - book.pending(line.item());
            if (shortfall > 0)
                wanted.add(new BigItemStack(line.item().copyWithCount(1), shortfall));
        }
        if (moved) {
            idle = 0;
            this.moved++;
            notifyChange();
        }
        if (done || TrolleyItem.isFull(held)) {
            dispatch();
            return;
        }
        if (--orderWait <= 0 && !wanted.isEmpty()) {
            orderWait = ORDER_ROUNDS;
            if (book.order(level, order, wanted, ticketAddress(), RequestType.RESTOCK))
                notifyChange();
        }
        if (!moved && book.isEmpty()) {
            if (++idle >= PATIENCE && !TrolleyItem.isEmpty(held))
                dispatch();
        } else {
            idle = 0;
        }
    }

    /** Loads one stack of ordered goods (loose, or a whole package of them); true if anything moved. */
    private boolean loadOrdered(IItemHandler inventory, TrolleyOrder order) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack probe = inventory.extractItem(slot, 64, true);
            if (probe.isEmpty())
                continue;
            if (PackageItem.isPackage(probe)) {
                if (unpack(inventory, slot, probe, order))
                    return true;
                continue;
            }
            TrolleyOrder.Line line = order.line(probe);
            if (line == null || !TrolleyItem.mayCarry(level, held, probe))
                continue;
            int count = Math.min(probe.getCount(), missing(held, line));
            if (count <= 0)
                continue;
            count -= TrolleyItem.insert(held, probe.copyWithCount(count), true).getCount();
            if (count <= 0)
                continue;
            ItemStack taken = inventory.extractItem(slot, count, false);
            if (taken.isEmpty())
                continue;
            book.arrived(taken, taken.getCount());
            TrolleyItem.insert(held, taken, false);
            return true;
        }
        return false;
    }

    /** Empties one package into the trolley, only when it is for this ticket and everything in it fits. */
    private boolean unpack(IItemHandler inventory, int slot, ItemStack box, TrolleyOrder order) {
        if (!OrderBook.unpackable(box, order, ticketAddress()))
            return false;
        ItemStackHandler contents = PackageItem.getContents(box);
        ItemStack trial = held.copy();
        for (int i = 0; i < contents.getSlots(); i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty() && (!TrolleyItem.mayCarry(level, trial, stack) || !TrolleyItem.insert(trial, stack, false).isEmpty()))
                return false;
        }
        if (inventory.extractItem(slot, 1, false).isEmpty())
            return false;
        for (int i = 0; i < contents.getSlots(); i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) {
                book.arrived(stack, stack.getCount());
                TrolleyItem.insert(held, stack, false);
            }
        }
        return true;
    }

    @Override
    public List<OpenLine> openLines() {
        List<OpenLine> lines = new ArrayList<>();
        if (!holdsTrolley())
            return lines;
        for (TrolleyOrder.Line line : order().lines()) {
            int missing = missing(held, line);
            if (missing > 0)
                lines.add(new OpenLine(line.item(), missing, ticketAddress()));
        }
        return lines;
    }
}
