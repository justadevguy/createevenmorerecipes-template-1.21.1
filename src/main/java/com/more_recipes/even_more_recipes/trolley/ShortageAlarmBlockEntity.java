package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The Shortage Alarm: holds an Order Ticket and every {@value #CHECK} ticks compares its amounts with the stock of the
 * ticket's network. While any item is short it emits redstone, rings once when the shortage starts, and lists what is
 * missing (on its goggles and on the line's Freight Board). It orders nothing.
 */
public class ShortageAlarmBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation, OrderSource {

    public static final int CHECK = 100;

    private ItemStack ticket = ItemStack.EMPTY;
    private final List<OpenLine> missing = new ArrayList<>();
    private int clientMissing;

    public ShortageAlarmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int missing() {
        return level != null && level.isClientSide ? clientMissing : missing.size();
    }

    @Override
    public ItemStack ticket() {
        return ticket;
    }

    @Override
    public void setTicket(ItemStack stack) {
        ticket = stack;
        check();
        setChanged();
        sendData();
    }

    @Override
    public List<OpenLine> openLines() {
        return missing;
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((level.getGameTime() + worldPosition.asLong()) % CHECK == 0)
            check();
    }

    private void check() {
        if (!(level instanceof ServerLevel))
            return;
        TrolleyOrder order = OrderTicketItem.order(ticket);
        List<OpenLine> next = new ArrayList<>();
        if (order.network().isPresent())
            for (TrolleyOrder.Line line : order.lines()) {
                int stock = LogisticsManager.getStockOf(order.network().get(), line.item(), null);
                if (stock < line.count())
                    next.add(new OpenLine(line.item(), line.count() - stock, OrderTicketItem.address(ticket)));
            }
        boolean changed = next.size() != missing.size();
        missing.clear();
        missing.addAll(next);
        boolean lit = !missing.isEmpty();
        BlockState state = getBlockState();
        if (state.getValue(BlockStateProperties.LIT) != lit) {
            level.setBlockAndUpdate(worldPosition, state.setValue(BlockStateProperties.LIT, lit));
            if (lit)
                level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1f, 1.2f);
        }
        if (changed) {
            setChanged();
            sendData();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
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
        if (clientPacket)
            tag.putInt("Missing", missing.size());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ticket = tag.contains("Ticket") ? ItemStack.parseOptional(registries, tag.getCompound("Ticket")) : ItemStack.EMPTY;
        if (clientPacket)
            clientMissing = tag.getInt("Missing");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.shortage.count", clientMissing))
            .withStyle(clientMissing > 0 ? ChatFormatting.RED : ChatFormatting.GREEN));
        for (Component line : OrderSource.describeTicket(ticket))
            tooltip.add(Component.literal("    ").append(line));
        return true;
    }
}
