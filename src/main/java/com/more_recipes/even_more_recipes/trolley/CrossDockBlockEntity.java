package com.more_recipes.even_more_recipes.trolley;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
 * The Cross-dock: splits a trolley carrying cargo for several addresses. It holds the mixed <b>source</b> and one empty
 * <b>target</b>; every {@value #INTERVAL} ticks (redstone pauses it) one stack of one address moves across. A target
 * holding all of that address leaves, the next empty trolley takes the next address, and the source leaves when only one
 * address is left. With no empty trolley for {@value #LONELY_ROUNDS} rounds the source goes on unsplit.
 */
public class CrossDockBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 10;
    public static final int LONELY_ROUNDS = 120;

    private ItemStack source = ItemStack.EMPTY;
    private ItemStack target = ItemStack.EMPTY;
    /** The address being moved into the target (null = none chosen yet). */
    private String group;
    private int cooldown = INTERVAL;
    private int idle;
    private long split;
    /** True while a trolley of the dock is planned out, so it is never planned back into the dock (transient). */
    private boolean launching;
    private boolean clientSource;
    private boolean clientTarget;

    public CrossDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long split() {
        return split;
    }

    int comparatorOutput() {
        return source.isEmpty() ? 0 : target.isEmpty() ? 7 : 15;
    }

    private static Set<String> addresses(ItemStack trolley) {
        Set<String> addresses = new HashSet<>();
        for (ItemStack cargo : TrolleyItem.cargo(trolley))
            if (!cargo.isEmpty())
                addresses.add(TrolleyItem.cargoAddress(trolley, cargo));
        return addresses;
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean isTerminal() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (Trains.count(stack) > 0)
            return 0;
        if (!(stack.getItem() instanceof TrolleyItem) || TankerTrolleyItem.is(stack) || launching || isReserved()
            || routeCheck(stack) < 0)
            return 0;
        if (TrolleyItem.isEmpty(stack))
            return !source.isEmpty() && target.isEmpty() ? 1 : 0;
        return source.isEmpty() && !TrolleyItem.isLocked(stack) && (addresses(stack).size() > 1 || routeCheck(stack) > 0) ? 1 : 0;
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        ItemStack arrived = item.stack.copy();
        boolean trolley = arrived.getItem() instanceof TrolleyItem;
        if (trolley)
            Routes.arrived(arrived, worldPosition);
        if (trolley && !TrolleyItem.isEmpty(arrived) && source.isEmpty()) {
            source = arrived;
            group = null;
        } else if (trolley && TrolleyItem.isEmpty(arrived) && target.isEmpty()) {
            target = arrived;
            group = null;
        } else {
            dropFlight(item);
            return;
        }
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
        if (source.isEmpty()) {
            send(false);
            return;
        }
        if (addresses(source).size() <= 1) {
            // Nothing left to split: the source goes on, and so does a target that has cargo.
            if (!target.isEmpty())
                send(false);
            else
                send(true);
            return;
        }
        if (target.isEmpty()) {
            if (++idle >= LONELY_ROUNDS)
                send(true);
            return;
        }
        if (moveOneStack()) {
            idle = 0;
            notifyChange();
        } else {
            send(false);
        }
    }

    /** Moves one stack of the chosen address into the target; false when there is none left or it does not fit. */
    private boolean moveOneStack() {
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(source);
        for (int i = 0; i < cargo.size(); i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty() || !TrolleyItem.mayCarry(level, target, stack))
                continue;
            String address = TrolleyItem.cargoAddress(source, stack);
            if (group != null && !group.equals(address))
                continue;
            ItemStack rest = TrolleyItem.insert(target, stack, false);
            if (rest.getCount() == stack.getCount())
                continue;
            group = address;
            cargo.set(i, rest);
            TrolleyItem.setCargo(source, cargo);
            return true;
        }
        return false;
    }

    /** Sends the source or the target on; a failed launch is retried after {@value LoadingStationBlockEntity#RETRY} ticks. */
    private void send(boolean fromSource) {
        ItemStack trolley = fromSource ? source : target;
        if (trolley.isEmpty())
            return;
        boolean splitTarget = !fromSource && !TrolleyItem.isEmpty(trolley);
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
        if (fromSource) {
            source = ItemStack.EMPTY;
        } else {
            target = ItemStack.EMPTY;
            if (splitTarget)
                split++;
        }
        group = null;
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
        tag.putLong("Split", split);
        if (clientPacket) {
            tag.putBoolean("HasSource", !source.isEmpty());
            tag.putBoolean("HasTarget", !target.isEmpty());
            return;
        }
        if (!source.isEmpty())
            tag.put("Source", source.save(registries));
        if (!target.isEmpty())
            tag.put("Target", target.save(registries));
        if (group != null)
            tag.putString("Group", group);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        split = tag.getLong("Split");
        if (clientPacket) {
            clientSource = tag.getBoolean("HasSource");
            clientTarget = tag.getBoolean("HasTarget");
            return;
        }
        source = tag.contains("Source") ? ItemStack.parseOptional(registries, tag.getCompound("Source")) : ItemStack.EMPTY;
        target = tag.contains("Target") ? ItemStack.parseOptional(registries, tag.getCompound("Target")) : ItemStack.EMPTY;
        group = tag.contains("Group") ? tag.getString("Group") : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.cross."
            + (!clientSource ? "idle" : clientTarget ? "splitting" : "waiting"))).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.cross.split", split))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
