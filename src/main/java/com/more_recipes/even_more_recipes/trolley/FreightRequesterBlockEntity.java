package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Freight Requester's ticket and last order. */
public class FreightRequesterBlockEntity extends RailPartBlockEntity implements OrderSource, IHaveGoggleInformation {

    private ItemStack ticket = ItemStack.EMPTY;
    private final OrderBook book = new OrderBook();
    private boolean lastSent;
    private int orders;

    public FreightRequesterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        lastSent = false;
        changed();
    }

    public boolean lastSent() {
        return lastSent;
    }

    public int orders() {
        return orders;
    }

    /** Orders the whole ticket once (what the network has of it). */
    void request() {
        TrolleyOrder order = OrderTicketItem.order(ticket);
        List<BigItemStack> wanted = new ArrayList<>();
        for (TrolleyOrder.Line line : order.lines())
            wanted.add(new BigItemStack(line.item().copyWithCount(1), line.count()));
        book.clear();
        lastSent = book.order(level, order, wanted, OrderTicketItem.address(ticket), RequestType.REDSTONE);
        if (lastSent)
            orders++;
        changed();
    }

    private void changed() {
        setChanged();
        sendData();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((level.getGameTime() + worldPosition.asLong()) % 100 == 0)
            book.expire(level);
    }

    /** What the last order asked for, until it times out (deliveries cannot be seen from here). */
    @Override
    public List<OpenLine> openLines() {
        List<OpenLine> lines = new ArrayList<>();
        for (TrolleyOrder.Line line : OrderTicketItem.order(ticket).lines())
            if (book.pending(line.item()) > 0)
                lines.add(new OpenLine(line.item(), book.pending(line.item()), OrderTicketItem.address(ticket)));
        return lines;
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
        tag.putBoolean("Sent", lastSent);
        tag.putInt("Orders", orders);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ticket = tag.contains("Ticket") ? ItemStack.parseOptional(registries, tag.getCompound("Ticket")) : ItemStack.EMPTY;
        book.read(tag, "Ordered", registries);
        lastSent = tag.getBoolean("Sent");
        orders = tag.getInt("Orders");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        for (Component line : OrderSource.describeTicket(ticket))
            tooltip.add(Component.literal("    ").append(line));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.requester.orders", orders))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
