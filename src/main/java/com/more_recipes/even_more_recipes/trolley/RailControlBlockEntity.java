package com.more_recipes.even_more_recipes.trolley;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The block entity of the Signal Block, Rail Booster, Rail Brake, Trolley Detector, Fill Detector, Merge Gate, Cargo
 * Detector, Line Monitor and Fluid Detector (the kind comes from the block). It acts when a trolley is handed into it
 * ({@link #onEnter}): changes its speed, holds it, or counts it. The Line Monitor reads its network every
 * {@value Trolleys#MONITOR_REFRESH} ticks instead.
 */
public class RailControlBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private long passed;
    private String lastAddress = "";
    private int lastItems;
    /** Game time of the last trolley a signal let through (transient). */
    private long lastPass = -1_000_000L;
    /** Train Signal: game time the next train may pass (transient). */
    private long nextFree;
    /** Train Board: wagons of the last train (saved). */
    private int lastWagons;
    /** Game time the detector's pulse ends (transient). */
    private long pulseUntil;
    /** Fill Detector: the comparator strength of the trolley that just passed (transient) and the percent it showed (saved, for goggles and Display Links). */
    private int fillSignal;
    private int lastFill;
    /** Fluid Detector: the fluid (registry id, empty = none) and mB of the last Tanker Trolley (saved, for goggles and Display Links). */
    private String lastFluid = "";
    private int lastMb;
    /** Merge Gate: the side the last trolley came in on (transient) and what each held trolley waits for (transient). */
    private Direction mergeLast;
    private record Waiting(Direction side, long since) {}
    private final Map<TubeItem, Waiting> waiting = new IdentityHashMap<>();
    /** Cargo Detector: the filter on the top face (null for the other kinds). */
    private FilteringBehaviour filtering;
    /** Line Monitor: the last reading of the network (saved and synced for goggles and Display Links). */
    private int lastWear;
    private int lastOdometer;
    private int flight;
    private int maxFlight = 1;
    private int rate;

    public RailControlBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ControlKind kind() {
        return ((RailControlBlock) getBlockState().getBlock()).kind();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        if (getBlockState().getBlock() instanceof RailControlBlock block && block.kind() == ControlKind.CARGO) {
            filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP));
            behaviours.add(filtering);
        }
    }

    /** Cargo Detector: whether the filter is set (an unset filter accepts any cargo). */
    public boolean hasFilter() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    /** Cargo Detector: the items in the trolley's cargo that the filter accepts (all cargo when the filter is unset). */
    private int matching(ItemStack trolley) {
        int count = 0;
        for (ItemStack stack : TrolleyItem.cargo(trolley))
            if (!stack.isEmpty() && (!hasFilter() || filtering.test(stack)))
                count += stack.getCount();
        return count;
    }

    /** Wear Detector: how worn the last trolley was, in percent, and its odometer in blocks. */
    public int lastWear() {
        return lastWear;
    }

    public int lastOdometer() {
        return lastOdometer;
    }

    /** Line Monitor: trolleys in flight on the line, its limit and the arrivals during the last minute. */
    public int flight() {
        return flight;
    }

    public int maxFlight() {
        return maxFlight;
    }

    public int rate() {
        return rate;
    }

    /** Line Monitor comparator: 15 at the limit, at least 1 with any trolley in flight, 0 with none. */
    public int monitorSignal() {
        return flight <= 0 ? 0 : Math.max(1, Math.min(15, flight * 15 / Math.max(1, maxFlight)));
    }

    private boolean powered() {
        return getBlockState().getValue(RailPartBlock.POWERED);
    }

    public long passed() {
        return passed;
    }

    public String lastAddress() {
        return lastAddress;
    }

    public int lastItems() {
        return lastItems;
    }

    /** Fill Detector: the comparator output (0 once {@value Trolleys#FILL_HOLD} ticks have passed). */
    public int fillSignal() {
        return fillSignal;
    }

    /** Fill Detector: how full the last trolley was, in percent. */
    public int lastFill() {
        return lastFill;
    }

    /** Fluid Detector: mB in the last Tanker Trolley that passed. */
    public int lastMb() {
        return lastMb;
    }

    /** Fluid Detector: the name of the fluid the last Tanker Trolley carried ("empty" for none). */
    public Component lastFluidName() {
        if (!lastFluid.isEmpty()) {
            ResourceLocation id = ResourceLocation.tryParse(lastFluid);
            if (id != null && BuiltInRegistries.FLUID.containsKey(id))
                return new FluidStack(BuiltInRegistries.FLUID.get(id), 1).getHoverName();
        }
        return Component.translatable("createevenmorerecipes.trolley.fluid_detector.none");
    }

    /** Train Board: wagons behind the last train that passed. */
    public int lastWagons() {
        return lastWagons;
    }

    /** Trolleys a signal holds right now. */
    public int holding() {
        int held = 0;
        for (TubeItem item : items)
            if (item.speed <= 0)
                held++;
        return held;
    }

    private void light(boolean lit) {
        BlockState state = getBlockState();
        if (state.getValue(RailControlBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(RailControlBlock.LIT, lit), 3);
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void onEnter(TubeItem item) {
        super.onEnter(item);
        long now = level.getGameTime();
        switch (kind()) {
            case SIGNAL -> {
                if (powered() || now - lastPass < Trolleys.HEADWAY || holding() > 0) {
                    hold(item);
                    light(true);
                } else {
                    lastPass = now;
                }
            }
            case BOOSTER -> {
                float rail = localCap();
                float cap = Trolleys.conditioned(level, rail, Trolleys.effectiveCap(rail, item.stack), item.stack);
                if (powered() && item.speed < cap) {
                    item.speed = Math.min(cap, item.speed + Trolleys.BOOST);
                    resend(item);
                    light(true);
                    pulseUntil = now + 10;
                }
            }
            case BRAKE -> {
                if (!powered() && item.speed > Trolleys.BRAKE_SPEED) {
                    item.speed = Trolleys.BRAKE_SPEED;
                    resend(item);
                    light(true);
                    pulseUntil = now + 10;
                }
            }
            case FILL -> {
                passed++;
                lastFill = Math.round(TrolleyItem.fill(item.stack) * 100);
                fillSignal = TrolleyItem.fillSignal(item.stack);
                light(true);
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                pulseUntil = now + Trolleys.FILL_HOLD;
                setChanged();
                sendData();
            }
            case FLUID -> {
                // Only Tanker Trolleys are read; any other trolley runs through unnoticed.
                if (TankerTrolleyItem.is(item.stack)) {
                    FluidStack fluid = TankerTrolleyItem.fluid(item.stack);
                    passed++;
                    lastMb = fluid.getAmount();
                    lastFluid = fluid.isEmpty() ? "" : BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString();
                    lastFill = Math.round(TrolleyItem.fill(item.stack) * 100);
                    fillSignal = TrolleyItem.fillSignal(item.stack);
                    light(true);
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                    pulseUntil = now + Trolleys.FILL_HOLD;
                    setChanged();
                    sendData();
                }
            }
            case MERGE -> {
                Direction side = entrySide(item);
                if (holding() > 0 || now - lastPass < Trolleys.HEADWAY
                    || (TrolleyItem.priorityOf(item.stack) == 0 && side != null && side == mergeLast
                        && now - lastPass < Trolleys.MERGE_WAIT)) {
                    waiting.put(item, new Waiting(side, now));
                    hold(item);
                    light(true);
                } else {
                    passMerge(item, side, now);
                }
            }
            case CARGO -> {
                int matching = matching(item.stack);
                if (matching > 0) {
                    passed++;
                    lastAddress = TrolleyItem.address(item.stack);
                    lastItems = matching;
                    light(true);
                    pulseUntil = now + Trolleys.PULSE;
                    setChanged();
                    sendData();
                }
            }
            case MONITOR, DISPATCH -> {}
            case TRAIN_SIGNAL -> {
                if (powered() || now < nextFree || holding() > 0) {
                    hold(item);
                    light(true);
                } else {
                    nextFree = now + headway(item.stack);
                }
            }
            case TRAIN_BOARD -> {
                if (Trains.isTractor(item.stack)) {
                    passed++;
                    lastWagons = Trains.count(item.stack);
                    lastAddress = TrolleyItem.address(item.stack);
                    lastItems = Trains.cargoItems(item.stack);
                    fillSignal = Trains.signal(lastWagons);
                    light(true);
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                    pulseUntil = now + Trolleys.FILL_HOLD;
                    setChanged();
                    sendData();
                }
            }
            case WEAR -> {
                TrolleyCondition condition = TrolleyCondition.of(item.stack);
                boolean wearing = TrolleyCondition.wearOn(level);
                passed++;
                lastWear = condition.wearPercent();
                lastOdometer = condition.odometer();
                fillSignal = wearing && condition.wear() > 0 ? Math.max(1, lastWear * 15 / 100) : 0;
                light(wearing && condition.due());
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                pulseUntil = now + Trolleys.FILL_HOLD;
                setChanged();
                sendData();
            }
            case DETECTOR -> {
                passed++;
                lastAddress = TrolleyItem.address(item.stack);
                lastItems = TrolleyItem.count(item.stack);
                light(true);
                pulseUntil = now + Trolleys.PULSE;
                setChanged();
                sendData();
            }
        }
    }

    /** Merge Gate: the side {@code item} came in through (the route is searched, since the stack's position is not updated yet). */
    private Direction entrySide(TubeItem item) {
        for (int i = 1; i <= item.length(); i++)
            if (item.nodePos(i).equals(worldPosition))
                return Direction.from3DDataValue(item.route[i - 1]).getOpposite();
        return null;
    }

    /** Merge Gate: a trolley goes through now. */
    private void passMerge(TubeItem item, Direction side, long now) {
        mergeLast = side;
        lastPass = now;
        passed++;
        lastAddress = TrolleyItem.address(item.stack);
        lastItems = TrolleyItem.count(item.stack);
        setChanged();
        sendData();
    }

    @Override
    protected boolean canRelease(TubeItem item) {
        long now = level.getGameTime();
        if (kind() == ControlKind.MERGE) {
            if (now - lastPass < Trolleys.HEADWAY)
                return false;
            Waiting wait = waiting.get(item);
            if (TrolleyItem.priorityOf(item.stack) == 0 && wait != null && wait.side() != null && wait.side() == mergeLast
                && now - wait.since() < Trolleys.MERGE_WAIT)
                return false;
            waiting.remove(item);
            passMerge(item, wait == null ? null : wait.side(), now);
            return true;
        }
        if (kind() == ControlKind.TRAIN_SIGNAL) {
            if (powered() || now < nextFree)
                return false;
            nextFree = now + headway(item.stack);
            return true;
        }
        if (powered() || now - lastPass < Trolleys.HEADWAY)
            return false;
        lastPass = now;
        return true;
    }

    /** Train Signal: ticks the line stays closed behind a train. */
    private static long headway(ItemStack train) {
        return (long) Trolleys.HEADWAY * (1 + Trains.count(train));
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (kind() == ControlKind.SIGNAL || kind() == ControlKind.MERGE || kind() == ControlKind.TRAIN_SIGNAL) {
            boolean red = ((kind() == ControlKind.SIGNAL || kind() == ControlKind.TRAIN_SIGNAL) && powered()) || holding() > 0;
            if (red != getBlockState().getValue(RailControlBlock.LIT))
                light(red);
        } else if (kind() == ControlKind.MONITOR) {
            if (level.getGameTime() % Trolleys.MONITOR_REFRESH == 0)
                refreshMonitor();
        } else if (kind() == ControlKind.DISPATCH) {
            if (level.getGameTime() % Trolleys.MONITOR_REFRESH == 0)
                refreshDispatch();
        } else if (pulseUntil != 0 && level.getGameTime() >= pulseUntil) {
            pulseUntil = 0;
            light(false);
            if (fillSignal != 0) {
                fillSignal = 0;
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    }

    /** Line Monitor: reads the network's counters (cached, no scan) and tells the comparator and the clients when they changed. */
    private void refreshMonitor() {
        PneumaticNetwork network = network();
        int nowFlight = network.inFlight();
        int nowMax = Math.min(9999, network.maxInFlight());
        int nowRate = network.arrivalsPerMinute(level.getGameTime());
        if (nowFlight == flight && nowMax == maxFlight && nowRate == rate)
            return;
        int before = monitorSignal();
        flight = nowFlight;
        maxFlight = nowMax;
        rate = nowRate;
        if (monitorSignal() != before)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    /** Dispatch Monitor comparator: the number of unmet requests (capped at 15). */
    public int dispatchSignal() {
        return Math.min(15, Math.max(0, flight));
    }

    /**
     * Dispatch Monitor: reads the line's Dispatch Controller (found once and remembered; the line's cached part list is
     * walked again only when it is gone). The counters are reused: {@code flight} = unmet requests (-1 = no controller),
     * {@code maxFlight} = trolleys parked, {@code rate} = dispatches per minute.
     */
    private void refreshDispatch() {
        PneumaticNetwork network = network();
        DispatchControllerBlockEntity controller = controller(network);
        int pending = controller == null ? -1 : controller.pending();
        int parked = controller == null ? 0 : controller.parked();
        int sent = controller == null ? 0 : controller.sentPerMinute();
        if (pending == flight && parked == maxFlight && sent == rate)
            return;
        int before = dispatchSignal();
        flight = pending;
        maxFlight = parked;
        rate = sent;
        if (dispatchSignal() != before)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    private BlockPos controllerPos;

    private DispatchControllerBlockEntity controller(PneumaticNetwork network) {
        if (controllerPos != null && network.partPositions().contains(controllerPos.asLong())
            && level.getBlockEntity(controllerPos) instanceof DispatchControllerBlockEntity found)
            return found;
        controllerPos = null;
        for (long key : network.partPositions()) {
            BlockPos pos = BlockPos.of(key);
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof DispatchControllerBlockEntity found) {
                controllerPos = pos;
                return found;
            }
        }
        return null;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Passed", passed);
        tag.putString("LastAddress", lastAddress);
        tag.putInt("LastItems", lastItems);
        tag.putInt("LastFill", lastFill);
        tag.putInt("LastWear", lastWear);
        tag.putInt("LastOdometer", lastOdometer);
        tag.putInt("LastWagons", lastWagons);
        if (kind() == ControlKind.FLUID) {
            tag.putString("LastFluid", lastFluid);
            tag.putInt("LastMb", lastMb);
        }
        if (kind() == ControlKind.MONITOR || kind() == ControlKind.DISPATCH) {
            tag.putInt("Flight", flight);
            tag.putInt("MaxFlight", maxFlight);
            tag.putInt("Rate", rate);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        passed = tag.getLong("Passed");
        lastAddress = tag.getString("LastAddress");
        lastItems = tag.getInt("LastItems");
        lastFill = tag.getInt("LastFill");
        lastWear = tag.getInt("LastWear");
        lastOdometer = tag.getInt("LastOdometer");
        lastWagons = tag.getInt("LastWagons");
        lastFluid = tag.getString("LastFluid");
        lastMb = tag.getInt("LastMb");
        flight = tag.getInt("Flight");
        maxFlight = kind() == ControlKind.DISPATCH ? tag.getInt("MaxFlight") : Math.max(1, tag.getInt("MaxFlight"));
        rate = tag.getInt("Rate");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String key = "createevenmorerecipes.trolley.control." + kind().name().toLowerCase() + (powered() ? ".powered" : ".idle");
        tooltip.add(Component.literal("    ").append(Component.translatable(key)).withStyle(ChatFormatting.AQUA));
        if (kind() == ControlKind.FILL) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.control.fill_last",
                lastFill)).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.control.passed",
                passed)).withStyle(ChatFormatting.GRAY));
        }
        if (kind() == ControlKind.FLUID) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.fluid_detector.last",
                lastMb, lastFluidName())).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.control.passed",
                passed)).withStyle(ChatFormatting.GRAY));
        }
        if (kind() == ControlKind.WEAR) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.wear", lastWear))
                .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.odometer", lastOdometer))
                .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.control.passed",
                passed)).withStyle(ChatFormatting.GRAY));
        }
        if (kind() == ControlKind.MONITOR) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.monitor.flight",
                flight, maxFlight)).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.monitor.rate",
                rate)).withStyle(ChatFormatting.GRAY));
        }
        if (kind() == ControlKind.DISPATCH) {
            if (flight < 0) {
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.dispatch.none"))
                    .withStyle(ChatFormatting.RED));
            } else {
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.dispatch.pending", flight))
                    .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.dispatch.parked", maxFlight))
                    .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.dispatch.rate", rate))
                    .withStyle(ChatFormatting.GRAY));
            }
        }
        if (kind() == ControlKind.CARGO) {
            tooltip.add(Component.literal("    ").append(hasFilter()
                ? Component.translatable("createevenmorerecipes.trolley.control.filter", filtering.getFilter().getHoverName())
                : Component.translatable("createevenmorerecipes.trolley.control.filter_any")).withStyle(ChatFormatting.GRAY));
        }
        if (kind() == ControlKind.TRAIN_BOARD)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.train.last",
                lastWagons, lastItems)).withStyle(ChatFormatting.GRAY));
        if (kind() == ControlKind.DETECTOR || kind() == ControlKind.CARGO || kind() == ControlKind.MERGE
            || kind() == ControlKind.TRAIN_BOARD) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.control.passed",
                passed)).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.logistics2.tube.last",
                lastAddress.isEmpty() ? Component.translatable("createevenmorerecipes.logistics2.tube.no_address") : lastAddress))
                .withStyle(ChatFormatting.DARK_GRAY));
        }
        return true;
    }
}
