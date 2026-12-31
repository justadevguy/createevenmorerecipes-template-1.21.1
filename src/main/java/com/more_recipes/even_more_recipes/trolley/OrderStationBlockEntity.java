package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A station that holds an Order Ticket and remembers what it has ordered. */
public abstract class OrderStationBlockEntity extends LoadingStationBlockEntity implements OrderSource {

    protected ItemStack ticket = ItemStack.EMPTY;
    final OrderBook book = new OrderBook();

    protected OrderStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ItemStack ticket() {
        return ticket;
    }

    @Override
    public void setTicket(ItemStack stack) {
        ticket = stack;
        book.clear();
        invalidateNetwork();
        notifyChange();
    }

    protected TrolleyOrder order() {
        return OrderTicketItem.order(ticket);
    }

    protected String ticketAddress() {
        return OrderTicketItem.address(ticket);
    }

    /** The goggle lines below the station's own. */
    protected List<Component> ticketLines() {
        return OrderSource.describeTicket(ticket);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !ticket.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, ticket);
            ticket = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!ticket.isEmpty())
            tag.put("Ticket", ticket.save(registries));
        tag.put("Ordered", book.write(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ticket = tag.contains("Ticket") ? ItemStack.parseOptional(registries, tag.getCompound("Ticket")) : ItemStack.EMPTY;
        book.read(tag, "Ordered", registries);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        for (Component line : ticketLines())
            tooltip.add(Component.literal("    ").append(line));
        return true;
    }
}
