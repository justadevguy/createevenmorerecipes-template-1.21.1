package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Transshipment Dock. It holds two trolleys: the <b>source</b> (loaded, arrives first) and the <b>target</b> (arrives
 * while a source waits). Every {@value #INTERVAL} ticks (redstone pauses it) it moves one stack of cargo from the source
 * into the target. An emptied source is sent on (to a Load station or a depot); the target is sent on when it is full
 * or the source slot is empty and it carries cargo (to the nearest Unload station that takes its cargo). When nothing more can move for
 * {@value #IDLE_LIMIT} rounds (the target takes none of it) both leave, and a lone trolley leaves after
 * {@value #LONELY_ROUNDS} rounds. It is a fallback terminal: it takes a trolley only when no station wants it, or when a Route
 * Card names it as the next stop; stop conditions are ignored (like a depot).
 */
public class TransshipmentDockBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 10;
    public static final int IDLE_LIMIT = 3;
    public static final int LONELY_ROUNDS = 60;

    private ItemStack source = ItemStack.EMPTY;
    private ItemStack target = ItemStack.EMPTY;
    private int cooldown = INTERVAL;
    private int idle;
    private long moved;
    /** True while a trolley of the dock is being planned out, so the dock never plans a trolley back into itself (transient). */
    private boolean launching;
    private int clientSource = -1;
    private int clientTarget = -1;

    public TransshipmentDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long stacksMoved() {
        return moved;
    }

    int comparatorOutput() {
        int held = (source.isEmpty() ? 0 : 1) + (target.isEmpty() ? 0 : 1);
        return held == 2 ? 15 : held == 1 ? 7 : 0;
    }

    /** The trolley a Display Link shows: the source, else the target. */
    public ItemStack firstTrolley() {
        return source.isEmpty() ? target : source;
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean isTerminal() {
        return true;
    }

    /** Only when no station takes the trolley (or its Route Card names the dock): it would otherwise steal every loaded trolley. */
    @Override
    protected boolean isFallback() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (Trains.count(stack) > 0)
            return 0;
        if (!(stack.getItem() instanceof TrolleyItem) || TankerTrolleyItem.is(stack) || launching || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        return slotFor(stack, route > 0) == 0 ? 0 : 1;
    }

    /** 1 = the source slot, 2 = the target slot, 0 = none. A loaded trolley is a source, an empty one a target once a source waits. */
    private int slotFor(ItemStack trolley, boolean named) {
        if (!TrolleyItem.isEmpty(trolley)) {
            if (source.isEmpty())
                return 1;
            return target.isEmpty() && !TrolleyItem.isFull(trolley) ? 2 : 0;
        }
        if (target.isEmpty() && (named || !source.isEmpty()))
            return 2;
        return source.isEmpty() && named ? 1 : 0;
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        int slot = item.stack.getItem() instanceof TrolleyItem ? slotFor(item.stack, true) : 0;
        if (slot == 0) {
            dropFlight(item);
            return;
        }
        ItemStack arrived = item.stack.copy();
        Routes.arrived(arrived, worldPosition);
        if (slot == 1)
            source = arrived;
        else
            target = arrived;
        idle = 0;
        cooldown = INTERVAL;
        landed();
        notifyChange();
    }

    private void notifyChange() {
        setChanged();
        sendData();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    // ---- Working ------------------------------------------------------------------------------------------------

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((source.isEmpty() && target.isEmpty()) || --cooldown > 0)
            return;
        cooldown = INTERVAL;
        if (level.hasNeighborSignal(worldPosition))
            return;
        boolean both = !source.isEmpty() && !target.isEmpty();
        if (both && moveOneStack()) {
            idle = 0;
            moved++;
            notifyChange();
            return;
        }
        idle++;
        boolean stuck = both ? idle >= IDLE_LIMIT : idle >= LONELY_ROUNDS;
        boolean full = !target.isEmpty() && TrolleyItem.isFull(target);
        if (!source.isEmpty() && (TrolleyItem.isEmpty(source) || stuck))
            send(true);
        if (!target.isEmpty() && (full || stuck || source.isEmpty() && !TrolleyItem.isEmpty(target)))
            send(false);
    }

    /** Moves one stack from the source's cargo into the target; true if anything moved. */
    private boolean moveOneStack() {
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(source);
        for (int i = 0; i < cargo.size(); i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty() || !TrolleyItem.mayCarry(level, target, stack))
                continue;
            ItemStack rest = TrolleyItem.insert(target, stack, false);
            if (rest.getCount() == stack.getCount())
                continue;
            cargo.set(i, rest);
            TrolleyItem.setCargo(source, cargo);
            return true;
        }
        return false;
    }

    /** Sends the source or the target on; a failed launch is retried after {@value LoadingStationBlockEntity#RETRY} ticks. */
    private void send(boolean fromSource) {
        ItemStack trolley = fromSource ? source : target;
        launching = true;
        boolean launched;
        try {
            launched = launchTrolley(trolley, destination -> true);
        } finally {
            launching = false;
        }
        if (!launched) {
            cooldown = LoadingStationBlockEntity.RETRY;
            return;
        }
        if (fromSource)
            source = ItemStack.EMPTY;
        else
            target = ItemStack.EMPTY;
        idle = 0;
        notifyChange();
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server) {
            for (ItemStack stack : List.of(source, target))
                if (!stack.isEmpty())
                    Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, stack);
            source = ItemStack.EMPTY;
            target = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Moved", moved);
        if (!source.isEmpty())
            tag.put("Source", source.save(registries));
        if (!target.isEmpty())
            tag.put("Target", target.save(registries));
        if (clientPacket) {
            tag.putInt("SourceCount", source.isEmpty() ? -1 : TrolleyItem.count(source));
            tag.putInt("TargetCount", target.isEmpty() ? -1 : TrolleyItem.count(target));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        moved = tag.getLong("Moved");
        source = tag.contains("Source") ? ItemStack.parseOptional(registries, tag.getCompound("Source")) : ItemStack.EMPTY;
        target = tag.contains("Target") ? ItemStack.parseOptional(registries, tag.getCompound("Target")) : ItemStack.EMPTY;
        clientSource = tag.contains("SourceCount") ? tag.getInt("SourceCount") : (source.isEmpty() ? -1 : TrolleyItem.count(source));
        clientTarget = tag.contains("TargetCount") ? tag.getInt("TargetCount") : (target.isEmpty() ? -1 : TrolleyItem.count(target));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(slotLine("createevenmorerecipes.trolley.dock.source", clientSource))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(slotLine("createevenmorerecipes.trolley.dock.target", clientTarget))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.station.moved", moved))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }

    private static Component slotLine(String key, int count) {
        return count < 0 ? Component.translatable(key + "_none") : Component.translatable(key, count);
    }
}
