package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import com.more_recipes.even_more_recipes.supply.contracts.ContractLedger;
import com.more_recipes.even_more_recipes.supply.contracts.ContractRef;
import java.util.UUID;

/** Orders its rows from the network to an address every interval, and once on each rising redstone edge. */
public class SchedulerBlockEntity extends RulesBlockEntity {

    /** Ticks: off, 30 s, 1, 5, 10 and 30 minutes. */
    public static final int[] INTERVALS = {0, 600, 1200, 6000, 12000, 36000};

    private String address = "";
    private int interval;
    private int waited;
    private boolean powered;
    /** -1 before the first send, else an {@link OrderSlips.Result} ordinal. */
    private int last = -1;
    /** A standing contract this scheduler keeps filling: one order per round. */
    private UUID followOwner;
    private UUID followInstance;
    private int sentRound = -1;

    public SchedulerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int interval() {
        return interval;
    }

    public int secondsLeft() {
        return interval == 0 ? -1 : Math.max(0, INTERVALS[interval] - waited) / 20;
    }

    public String address() {
        return address;
    }

    public void setAddress(String value) {
        address = value;
        changed();
    }

    public void setInterval(int value) {
        interval = Math.floorMod(value, INTERVALS.length);
        waited = 0;
        changed();
    }

    /** Takes over the order and address of an Order Slip. */
    /** The rows become what the contract still lacks. */
    private void fill(ContractRef ref) {
        rows.clear();
        for (ContractRef.Line line : ref.lines())
            if (line.have() < line.need() && !line.icon().isEmpty() && rows.size() < maxRows())
                rows.add(new Row(line.icon().copy(), line.need() - line.have(), 0));
        notifyUpdate();
    }

    public void follow(ContractRef ref) {
        followOwner = ref.owner();
        followInstance = ref.instance();
        sentRound = -1;
        changed();
    }

    public void load(OrderSlipData slip) {
        followOwner = null;
        rows.clear();
        for (BigItemStack entry : slip.order().stacks()) {
            if (rows.size() >= maxRows())
                break;
            if (!entry.stack.isEmpty() && entry.count > 0)
                rows.add(new Row(entry.stack.copyWithCount(1), Math.min(entry.count, MAX_ITEMS), 0));
        }
        address = slip.address();
        changed();
    }

    public void redstone(boolean now) {
        if (now == powered)
            return;
        powered = now;
        setChanged();
        if (now)
            send();
    }

    public void send() {
        ContractRef followed = null;
        if (followOwner != null) {
            followed = ContractLedger.get(level.getServer()).find(followOwner, followInstance);
            if (followed == null) {
                followOwner = null;
                rows.clear();
            } else if (followed.terms().round() == sentRound)
                return;
            else
                fill(followed);
        }
        List<BigItemStack> order = stacks(rows);
        last = order.isEmpty() ? OrderSlips.Result.EMPTY.ordinal() : OrderSlips.send(network,
            new OrderSlipData(PackageOrderWithCrafts.simple(order), address), followed == null, RequestType.REDSTONE).ordinal();
        if (followed != null && last == OrderSlips.Result.SENT.ordinal())
            sentRound = followed.terms().round();
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || interval == 0)
            return;
        if (++waited >= INTERVALS[interval]) {
            waited = 0;
            send();
        }
        setChanged();
    }

    @Override
    protected Row newRow(ItemStack stack) {
        return super.newRow(stack);
    }

    public Component status() {
        if (last < 0)
            return Component.translatable("createevenmorerecipes.order_scheduler.status.never");
        return Component.translatable("createevenmorerecipes.order_scheduler.status."
            + OrderSlips.Result.values()[last].name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public void screenData(CompoundTag data) {
        super.screenData(data);
        data.putString("Address", address);
        data.putInt("Interval", interval);
        data.putInt("Last", last);
        data.putInt("Left", secondsLeft());
    }

    @Override
    protected void goggleLines(List<Component> lines) {
        lines.add(Component.translatable("createevenmorerecipes.order_scheduler.to", address.isBlank() ? "-" : address));
        lines.add(status());
        super.goggleLines(lines);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Address", address);
        if (followOwner != null) {
            tag.putUUID("FollowOwner", followOwner);
            tag.putUUID("FollowInstance", followInstance);
            tag.putInt("SentRound", sentRound);
        }
        tag.putInt("Interval", interval);
        tag.putInt("Waited", waited);
        tag.putBoolean("Powered", powered);
        tag.putInt("Last", last);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        address = tag.getString("Address");
        followOwner = tag.hasUUID("FollowOwner") ? tag.getUUID("FollowOwner") : null;
        followInstance = followOwner == null ? null : tag.getUUID("FollowInstance");
        sentRound = tag.getInt("SentRound");
        interval = Math.floorMod(tag.getInt("Interval"), INTERVALS.length);
        waited = tag.getInt("Waited");
        powered = tag.getBoolean("Powered");
        last = tag.contains("Last") ? tag.getInt("Last") : -1;
    }
}
