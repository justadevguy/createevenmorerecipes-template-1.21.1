package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Trolley Depot. It stores trolleys and is a fallback terminal: an empty trolley that no Load station wants ends up
 * in one. Manual: a redstone pulse sends the first trolley to the nearest station that takes it. Auto: every
 * {@value #AUTO_INTERVAL} ticks (redstone pauses it) it sends an empty trolley to a Load station that has items to
 * give. A trolley is never sent to another depot.
 */
public class TrolleyDepotBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 16;
    public static final int AUTO_INTERVAL = 20;

    private final List<ItemStack> trolleys = new ArrayList<>();
    private boolean wasPowered;
    private int cooldown = AUTO_INTERVAL;

    public TrolleyDepotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean auto() {
        return getBlockState().getValue(TrolleyDepotBlock.AUTO);
    }

    /** Trolleys it can store. */
    protected int capacity() {
        return CAPACITY;
    }

    /** Whether it takes this trolley in (a Depot: empty ones only). */
    protected boolean takes(ItemStack trolley) {
        return TrolleyItem.isEmpty(trolley);
    }

    /** Whether Auto mode sends this trolley out (a Depot: empty ones only). */
    protected boolean autoSends(ItemStack trolley) {
        return TrolleyItem.isEmpty(trolley);
    }

    public boolean hasRoom() {
        return trolleys.size() < capacity();
    }

    public boolean isEmptyDepot() {
        return trolleys.isEmpty();
    }

    public int count() {
        return trolleys.size();
    }

    int comparatorOutput() {
        return trolleys.size() * 15 / capacity();
    }

    public void store(ItemStack trolley) {
        trolleys.add(trolley);
        notifyChange();
    }

    ItemStack takeLast() {
        ItemStack taken = trolleys.remove(trolleys.size() - 1);
        notifyChange();
        return taken;
    }

    private void notifyChange() {
        setChanged();
        sendData();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean isTerminal() {
        return true;
    }

    /** Used only when no station takes the trolley. */
    @Override
    protected boolean isFallback() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || !hasRoom())
            return 0;
        int route = routeCheck(stack);
        if (route != 0)
            return route > 0 ? 1 : 0; // a routed trolley comes only to its next stop
        return takes(stack) ? 1 : 0;
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        if (hasRoom() && item.stack.getItem() instanceof TrolleyItem) {
            ItemStack arrived = item.stack.copy();
            Routes.arrived(arrived, worldPosition);
            trolleys.add(arrived);
            landed();
            notifyChange();
        } else {
            dropFlight(item);
        }
    }

    // ---- Sending ------------------------------------------------------------------------------------------------

    @Override
    protected void serverTick() {
        super.serverTick();
        if (trolleys.isEmpty() && !wasPowered)
            return;
        if ((level.getGameTime() + worldPosition.asLong()) % 4 != 0)
            return;
        boolean powered = level.hasNeighborSignal(worldPosition);
        boolean rising = powered && !wasPowered;
        wasPowered = powered;
        if (trolleys.isEmpty())
            return;
        if (!auto()) {
            if (rising)
                send(0);
            return;
        }
        cooldown -= 4;
        if (cooldown > 0 || powered)
            return;
        cooldown = autoInterval();
        for (int i = 0; i < trolleys.size(); i++) {
            if (autoSends(trolleys.get(i)) && send(i))
                return;
        }
    }

    /** Ticks between two sends in Auto mode. */
    protected int autoInterval() {
        return AUTO_INTERVAL;
    }

    /** The trolley as it leaves (a Timetable Depot stamps its Route Card on it); must not change the stored stack unless it launches. */
    protected ItemStack prepare(ItemStack trolley) {
        return trolley;
    }

    /** The first stored trolley that is empty (a Rail Call Button's pick), or -1. */
    private int firstEmpty() {
        for (int i = 0; i < trolleys.size(); i++)
            if (TrolleyItem.isEmpty(trolleys.get(i)))
                return i;
        return -1;
    }

    /** Whether an empty trolley is stored here. */
    public boolean hasEmptyTrolley() {
        return firstEmpty() >= 0;
    }

    /** Sends an empty trolley with a one-stop route to {@code stop} (a call); false when none is stored or the line cannot move it. */
    public boolean dispatchTo(RouteData.Stop stop) {
        return dispatchMatching(TrolleyItem::isEmpty, stop);
    }

    /**
     * Sends the best stored trolley that {@code wanted} accepts (the highest priority tag first, then the oldest) to
     * {@code stop} with a one-stop route. False when none matches or the line cannot move it; one route is planned at most.
     */
    public boolean dispatchMatching(Predicate<ItemStack> wanted, RouteData.Stop stop) {
        int index = bestMatch(wanted);
        if (index < 0)
            return false;
        ItemStack trolley = trolleys.get(index).copy();
        Routes.set(trolley, RouteData.single(stop));
        if (!launchTrolley(trolley, destination -> destination.equals(stop.pos())))
            return false;
        trolleys.remove(index);
        notifyChange();
        return true;
    }

    /** Whether a stored trolley is accepted by {@code wanted} (a Dispatch Controller asks before it spends a route plan). */
    public boolean hasMatch(Predicate<ItemStack> wanted) {
        return bestMatch(wanted) >= 0;
    }

    private int bestMatch(Predicate<ItemStack> wanted) {
        int best = -1;
        for (int i = 0; i < trolleys.size(); i++)
            if (wanted.test(trolleys.get(i))
                && (best < 0 || TrolleyItem.priorityOf(trolleys.get(i)) > TrolleyItem.priorityOf(trolleys.get(best))))
                best = i;
        return best;
    }

    /** Stored trolleys without cargo. */
    public int emptyCount() {
        int empty = 0;
        for (ItemStack trolley : trolleys)
            if (TrolleyItem.isEmpty(trolley))
                empty++;
        return empty;
    }

    /** The first stored trolley (read by Display Links), or empty. */
    public ItemStack firstTrolley() {
        return trolleys.isEmpty() ? ItemStack.EMPTY : trolleys.get(0);
    }

    /** Launches the trolley in slot {@code index} toward the nearest station that takes it (never another depot, unless its route says so). */
    private boolean send(int index) {
        ItemStack trolley = prepare(trolleys.get(index));
        if (!launchTrolley(trolley, destination -> Routes.routed(trolley)
            || !(level.getBlockEntity(destination) instanceof TrolleyDepotBlockEntity)))
            return false;
        trolleys.remove(index);
        notifyChange();
        return true;
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server) {
            for (ItemStack stack : trolleys)
                Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, stack);
            trolleys.clear();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Count", trolleys.size());
        if (clientPacket || trolleys.isEmpty())
            return;
        ListTag list = new ListTag();
        for (ItemStack stack : trolleys)
            list.add(stack.save(registries));
        tag.put("Trolleys", list);
    }

    private int clientCount;

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        clientCount = tag.getInt("Count");
        if (clientPacket)
            return;
        trolleys.clear();
        for (Tag entry : tag.getList("Trolleys", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.parseOptional(registries, (CompoundTag) entry);
            if (!stack.isEmpty())
                trolleys.add(stack);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(auto() ? "createevenmorerecipes.trolley.depot.auto"
            : "createevenmorerecipes.trolley.depot.manual")).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.depot.stored",
            clientCount, capacity())).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
