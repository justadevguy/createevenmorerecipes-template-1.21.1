package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A Loading Station. It holds one trolley at a time (a route ends here):
 * <ul>
 * <li><b>Load</b>: accepts an empty trolley while the inventory it faces has something to give, and every
 * {@value #INTERVAL} ticks moves one stack of the inventory into it. When the trolley is full, or nothing moved for
 * {@value #IDLE_LIMIT} rounds, it is sent to the nearest Unload station that can take its cargo.</li>
 * <li><b>Unload</b>: accepts a loaded trolley while the inventory it faces takes its first item, and moves one stack
 * of the cargo into the inventory each round. When the trolley is empty it is sent to the nearest Load station that
 * wants a trolley, else back to a Trolley Depot.</li>
 * </ul>
 * Redstone pauses it. A trolley that cannot be sent yet waits and is retried every {@value #RETRY} ticks.
 */
public class LoadingStationBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 10;
    public static final int IDLE_LIMIT = 3;
    public static final int RETRY = 20;

    protected ItemStack held = ItemStack.EMPTY;
    private int cooldown = INTERVAL;
    protected int idle;
    protected long moved;
    /** The condition of the stop the held trolley reached ({@link StopConditions}) and, for a wait, when it ends. */
    private int condition;
    private int conditionSeconds;
    private long waitUntil;
    /** Game time the held trolley arrived (0 = unknown). */
    private long arrivedAt;
    /** Set by a Return Stamp: a loaded trolley leaving here comes back once it is emptied. */
    private boolean returns;
    /** Client: what the goggles show. */
    private boolean clientHolds;
    private int clientCount;

    public LoadingStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public StationMode mode() {
        return getBlockState().getValue(LoadingStationBlock.MODE);
    }

    public boolean holdsTrolley() {
        return !held.isEmpty();
    }

    /** The trolley held here (read by Display Links on the server). */
    public ItemStack heldTrolley() {
        return held;
    }

    public long itemsMoved() {
        return moved;
    }

    /** Whether a stack may be loaded into a trolley here (a Package Stop: packages only). */
    protected boolean cargoAllowed(ItemStack stack) {
        return true;
    }

    /** Whether this station unloads {@code cargo} of {@code trolley} (an Addressed Station: only what is addressed to it). */
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        return true;
    }

    /** Whether this Unload station takes the trolley by its address (a plain station takes only unaddressed trolleys). */
    protected boolean addressAccepted(ItemStack trolley) {
        return TrolleyItem.address(trolley).isEmpty();
    }

    /** Whether a Trolley Lock lets this station unload the trolley (only an Addressed Station with a matching address filter does). */
    protected boolean lockAllows(ItemStack trolley, ItemStack cargo) {
        return false;
    }

    /** {@link #unloadsHere} plus the trolley's lock. */
    protected final boolean unloadAllowed(ItemStack trolley, ItemStack cargo) {
        return unloadsHere(trolley, cargo) && (!TrolleyItem.isLocked(trolley) || lockAllows(trolley, cargo));
    }

    /** Called when a stack of {@code cargo} was unloaded here (for Display Link counters). */
    protected void unloaded(ItemStack trolley, ItemStack cargo) {}

    private boolean anyUnloadable(ItemStack trolley) {
        for (ItemStack cargo : TrolleyItem.cargo(trolley))
            if (!cargo.isEmpty() && unloadAllowed(trolley, cargo))
                return true;
        return false;
    }

    /** Ticks between two working rounds (the Bronze, Steel and Titanium Loading Stations are faster). */
    protected int interval() {
        return INTERVAL;
    }

    /** Stacks moved per working round. */
    protected int stacksPerRound() {
        return 1;
    }

    protected IItemHandler inventory() {
        Direction facing = getBlockState().getValue(LoadingStationBlock.FACING);
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean isTerminal() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || TankerTrolleyItem.is(stack) || !held.isEmpty() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return 0;
        if (route > 0)
            return 1; // a stop of the trolley's route: it works here whatever the mode, then goes on
        if (mode() == StationMode.LOAD) {
            if (!TrolleyItem.isEmpty(stack))
                return 0;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack probe = inventory.extractItem(slot, 1, true);
                if (!probe.isEmpty() && cargoAllowed(probe) && TrolleyItem.mayCarry(level, stack, probe))
                    return 1;
            }
            return 0;
        }
        if (!addressAccepted(stack))
            return 0;
        for (ItemStack cargo : TrolleyItem.cargo(stack))
            if (!cargo.isEmpty() && unloadAllowed(stack, cargo))
                return ItemHandlerHelper.insertItem(inventory, cargo.copyWithCount(1), true).isEmpty() ? 1 : 0;
        return 0;
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        if (held.isEmpty() && item.stack.getItem() instanceof TrolleyItem) {
            held = item.stack.copy();
            setCondition(Routes.arrived(held, worldPosition));
            idle = 0;
            arrivedAt = level.getGameTime();
            cooldown = interval();
            landed();
            notifyChange();
        } else {
            // Cannot happen while reservations hold; kept so a trolley is never lost silently.
            dropFlight(item);
        }
    }

    private void setCondition(RouteData.Stop reached) {
        condition = reached == null ? StopConditions.NONE : reached.cond();
        conditionSeconds = reached == null ? 0 : reached.seconds();
        waitUntil = condition == StopConditions.WAIT ? level.getGameTime() + conditionSeconds * 20L : 0;
    }

    /** Whether a Dispatch Controller may send an idle empty trolley here back to a depot (not an Ejector, which waits to be emptied). */
    protected boolean returnsWhenIdle() {
        return true;
    }

    /** Whether the held trolley is an idle empty one: Load mode, no route, no stop condition, here for {@code ticks} ticks. */
    public boolean isIdleEmpty(long ticks) {
        if (held.isEmpty() || !returnsWhenIdle() || mode() != StationMode.LOAD || condition != StopConditions.NONE
            || !TrolleyItem.isEmpty(held) || Routes.routed(held))
            return false;
        if (arrivedAt == 0)
            arrivedAt = level.getGameTime();
        return level.getGameTime() - arrivedAt >= ticks;
    }

    /** Sends the idle trolley to {@code stop} with a one-stop route (a Dispatch Controller's auto return). */
    public boolean sendHome(RouteData.Stop stop) {
        if (held.isEmpty())
            return false;
        ItemStack trolley = held.copy();
        Routes.set(trolley, RouteData.single(stop));
        if (!launchTrolley(trolley, destination -> destination.equals(stop.pos())))
            return false;
        held = ItemStack.EMPTY;
        notifyChange();
        return true;
    }

    /** Whether the "until loaded" and "until empty" stop conditions apply here (not at an Upgrade Bench). */
    protected boolean cargoConditions() {
        return true;
    }

    /** Whether the stop condition of the held trolley lets it leave (a wait is a minimum; loaded / empty only apply to the matching mode). */
    private boolean mayDepart() {
        return switch (condition) {
            case StopConditions.WAIT -> level.getGameTime() >= waitUntil;
            case StopConditions.LOADED -> !cargoConditions() || mode() != StationMode.LOAD || TrolleyItem.isFull(held);
            case StopConditions.EMPTY -> !cargoConditions() || mode() != StationMode.UNLOAD || TrolleyItem.count(held) == 0;
            default -> true;
        };
    }

    protected void notifyChange() {
        setChanged();
        sendData();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    // ---- Working ------------------------------------------------------------------------------------------------

    @Override
    protected void serverTick() {
        super.serverTick();
        if (--cooldown > 0 || held.isEmpty())
            return;
        cooldown = interval();
        if (level.hasNeighborSignal(worldPosition))
            return;
        work();
    }

    /** One working round with the held trolley (a Fluid Station moves fluid instead). */
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        if (mode() == StationMode.LOAD)
            workLoad(inventory);
        else
            workUnload(inventory);
    }

    private void workLoad(IItemHandler inventory) {
        int stacks = loadStacks(inventory);
        if (stacks > 0) {
            idle = 0;
            moved += stacks;
            notifyChange();
            return;
        }
        idle++;
        // A routed trolley goes on after the idle rounds even when it is empty (nothing to load here).
        if (idle >= IDLE_LIMIT && Routes.routed(held) || !TrolleyItem.isEmpty(held) && (TrolleyItem.isFull(held) || idle >= IDLE_LIMIT))
            dispatch();
    }

    private void workUnload(IItemHandler inventory) {
        int stacks = unloadStacks(inventory);
        if (stacks > 0) {
            idle = 0;
            moved += stacks;
            notifyChange();
            return;
        }
        if (!anyUnloadable(held))
            dispatch();
    }

    /** One round of loading: up to {@link #stacksPerRound} stacks; returns how many moved (a Vault Dock does it in one pass). */
    protected int loadStacks(IItemHandler inventory) {
        int stacks = 0;
        while (stacks < stacksPerRound() && loadOneStack(inventory))
            stacks++;
        return stacks;
    }

    /** One round of unloading, like {@link #loadStacks}. */
    protected int unloadStacks(IItemHandler inventory) {
        int stacks = 0;
        while (stacks < stacksPerRound() && unloadOneStack(inventory))
            stacks++;
        return stacks;
    }

    /** Moves one stack from the inventory into the held trolley; true if anything moved. */
    protected boolean loadOneStack(IItemHandler inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack probe = inventory.extractItem(slot, 64, true);
            if (probe.isEmpty() || !cargoAllowed(probe) || !TrolleyItem.mayCarry(level, held, probe))
                continue;
            int fits = probe.getCount() - TrolleyItem.insert(held, probe, true).getCount();
            if (fits <= 0)
                continue;
            ItemStack taken = inventory.extractItem(slot, fits, false);
            if (taken.isEmpty())
                continue;
            ItemStack rest = TrolleyItem.insert(held, taken, false);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(inventory, rest, false);
            return true;
        }
        return false;
    }

    /** Moves one stack from the held trolley into the inventory; true if anything moved. */
    private boolean unloadOneStack(IItemHandler inventory) {
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(held);
        for (int i = 0; i < cargo.size(); i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty() || !unloadAllowed(held, stack))
                continue;
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            if (left.getCount() == stack.getCount())
                continue;
            unloaded(held, stack.copyWithCount(stack.getCount() - left.getCount()));
            cargo.set(i, left);
            TrolleyItem.setCargo(held, cargo);
            return true;
        }
        return false;
    }

    /** Sends the held trolley on; waits (and retries later) when no destination takes it or the line cannot move it. */
    protected void dispatch() {
        if (!mayDepart())
            return;
        ItemStack leaving = stampOrReturn();
        if (launchTrolley(leaving, destination -> true) || leaving != held && launchTrolley(held, destination -> true)) {
            held = ItemStack.EMPTY;
            condition = StopConditions.NONE;
            idle = 0;
            notifyChange();
        } else {
            cooldown = RETRY;
        }
    }

    // ---- Return Stamp -------------------------------------------------------------------------------------------

    public boolean returnsTrolleys() {
        return returns;
    }

    /** Toggles the Return Stamp; returns the new state. */
    boolean toggleReturns() {
        returns = !returns;
        notifyChange();
        return returns;
    }

    /**
     * The trolley as it leaves: stamped with this station when a stamped Load station sends it loaded, and sent back to
     * its stamp once it leaves a station empty (a trolley with its own Route Card is left alone).
     */
    private ItemStack stampOrReturn() {
        boolean empty = TrolleyItem.isEmpty(held);
        if (returns && mode() == StationMode.LOAD && !empty) {
            ItemStack stamped = held.copy();
            stamped.set(Trolleys.RETURN, worldPosition);
            return stamped;
        }
        BlockPos home = held.get(Trolleys.RETURN);
        if (home == null || !empty || Routes.routed(held) || home.equals(worldPosition))
            return held;
        ItemStack back = held.copy();
        back.remove(Trolleys.RETURN);
        Routes.set(back, RouteData.single(new RouteData.Stop(home, "block.createevenmorerecipes.loading_station", "")));
        return back;
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    protected int heldCount() {
        return items.size();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !held.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, held);
            held = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket && arrivedAt > 0)
            tag.putLong("ArrivedAt", arrivedAt);
        tag.putLong("Moved", moved);
        if (returns)
            tag.putBoolean("Returns", true);
        if (!held.isEmpty())
            tag.put("Held", held.save(registries));
        if (condition != StopConditions.NONE) {
            tag.putInt("Cond", condition);
            tag.putInt("CondSeconds", conditionSeconds);
            tag.putLong("WaitUntil", waitUntil);
        }
        if (clientPacket)
            tag.putInt("Count", held.isEmpty() ? 0 : TrolleyItem.count(held));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        arrivedAt = tag.getLong("ArrivedAt");
        moved = tag.getLong("Moved");
        returns = tag.getBoolean("Returns");
        held = tag.contains("Held") ? ItemStack.parseOptional(registries, tag.getCompound("Held")) : ItemStack.EMPTY;
        condition = held.isEmpty() ? StopConditions.NONE : tag.getInt("Cond");
        conditionSeconds = tag.getInt("CondSeconds");
        waitUntil = tag.getLong("WaitUntil");
        clientHolds = !held.isEmpty();
        clientCount = tag.getInt("Count");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.trolley.station.mode." + mode().getSerializedName())).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(clientHolds
            ? Component.translatable("createevenmorerecipes.trolley.station.holding", clientCount)
            : Component.translatable("createevenmorerecipes.trolley.station.waiting")).withStyle(ChatFormatting.GRAY));
        if (clientHolds && condition != StopConditions.NONE)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.station.condition",
                StopConditions.describe(new RouteData.Stop(worldPosition, "", "", condition, conditionSeconds)))).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.station.moved",
            moved)).withStyle(ChatFormatting.GRAY));
        if (returns)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.return.stamped"))
                .withStyle(ChatFormatting.GOLD));
        return true;
    }
}
