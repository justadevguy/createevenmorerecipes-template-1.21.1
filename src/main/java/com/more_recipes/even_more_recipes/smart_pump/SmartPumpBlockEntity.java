package com.more_recipes.even_more_recipes.smart_pump;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * The Smart Mechanical Pump: a Mechanical Pump with a fluid filter slot, a mode, and the settings of
 * {@link SmartPumpMode}. The two filter slots and the mode box sit on the output flange (see
 * {@link SmartPumpGeometry}); the settings screen holds the numbers.
 * <ul>
 * <li>NORMAL pumps whenever the redstone rule allows, LIMITED never moves more than {@link #getFlowLimit} mB/t,
 * METERED adds {@link #getMeterBatch} mB to its tank of allowance on every redstone rising edge and pumps until that is
 * spent, STOCK_DEMAND pumps while the tuned network holds fewer than {@link #getDemandTarget} of the demand item.</li>
 * <li>The mixins ask {@link SmartPumpControl}: a pump that is not pumping makes no pressure, and a network moves at
 * most {@link #flowBudget} mB per tick through it.</li>
 * </ul>
 */
public class SmartPumpBlockEntity extends PumpBlockEntity implements SmartPumpControl {

    public static final int MAX_METER_BATCH = 64000;
    public static final int MAX_DEMAND_TARGET = 100000;
    public static final int STOCK_INTERVAL = 40;
    private static final int SYNC_INTERVAL = 10;
    private static final int WINDOW = 20;
    private static final String K = "createevenmorerecipes.smart_pump.";

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private SidedFilteringBehaviour filtering;
    private ScrollOptionBehaviour<SmartPumpMode> mode;

    // Settings (saved and synced).
    private boolean invert;
    private RedstoneMode redstoneMode = RedstoneMode.IGNORE;
    private int flowLimit;
    private int meterBatch = 1000;
    private int demandTarget = 64;
    @Nullable
    private UUID network;
    private int meterRemaining;

    // State. `pumping` is what the mixins read (server: computed each tick, client: synced copy).
    private boolean pumping = true;
    private int displayedRate;
    private int networkStock = -1;
    private int lastPowered = -1;
    private Direction lastFacing;

    // Server only.
    private int flowBudget = Integer.MAX_VALUE;
    private final int[] window = new int[WINDOW];
    private int windowIndex;
    private int windowSum;
    private int stockTimer;
    private boolean stockBelow;
    private boolean stockKnown;
    private boolean demandPending;
    private int syncTimer;
    private int syncedRemaining = -1;
    private int syncedStock = -2;

    public SmartPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        flowLimit = Math.max(1, maxRate() / 2);
        lastFacing = facingOf(state);
    }

    // --- behaviours ---

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(filtering = new SidedFilteringBehaviour(this, new FilterSlot(), this::makeFilter, this::isFilterSide));
        mode = new ScrollOptionBehaviour<>(SmartPumpMode.class, Component.translatable(K + "mode"), this, new ModeSlot());
        mode.withCallback(value -> onModeChanged());
        behaviours.add(mode);
    }

    private FilteringBehaviour makeFilter(Direction side, FilteringBehaviour filter) {
        if (side == fluidSide(getBlockState())) {
            filter.forFluids().withCallback(this::onFluidFilterChanged);
        } else {
            filter.onlyActiveWhen(this::demandActive);
            filter.setLabel(Component.translatable(K + "demand_item"));
            filter.withCallback(stack -> stockTimer = 0);
        }
        return filter;
    }

    private boolean isFilterSide(Direction side) {
        BlockState state = getBlockState();
        return side == fluidSide(state) || side == demandSide(state);
    }

    private boolean demandActive() {
        return mode != null && mode.get() == SmartPumpMode.STOCK_DEMAND;
    }

    private void onFluidFilterChanged(ItemStack newFilter) {
        if (level != null && !level.isClientSide)
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
    }

    private void onModeChanged() {
        stockTimer = 0;
        setChanged();
    }

    private static Direction facingOf(BlockState state) {
        return state.hasProperty(PumpBlock.FACING) ? state.getValue(PumpBlock.FACING) : Direction.UP;
    }

    /** The world side of the fluid filter slot (output flange, model north). */
    private static Direction fluidSide(BlockState state) {
        return SmartPumpGeometry.toWorld(SmartPumpGeometry.FILTER_SIDE, facingOf(state));
    }

    /** The world side of the Stock Demand item slot (output flange, model south). */
    private static Direction demandSide(BlockState state) {
        return SmartPumpGeometry.toWorld(SmartPumpGeometry.DEMAND_SIDE, facingOf(state));
    }

    /**
     * A wrench flips the pump's FACING, which moves both slots to the other flange. The filters are stored per world
     * side, so rebuild them for the new sides and put each filter back in its own role.
     */
    private void syncFacing() {
        Direction facing = facingOf(getBlockState());
        if (facing == lastFacing || filtering == null)
            return;
        Direction oldFluid = SmartPumpGeometry.toWorld(SmartPumpGeometry.FILTER_SIDE, lastFacing);
        Direction oldDemand = SmartPumpGeometry.toWorld(SmartPumpGeometry.DEMAND_SIDE, lastFacing);
        ItemStack fluid = filtering.getFilter(oldFluid).copy();
        ItemStack demand = filtering.getFilter(oldDemand).copy();
        // Empty first: removing a filter drops a filter item it holds.
        filtering.setFilter(oldFluid, ItemStack.EMPTY);
        filtering.setFilter(oldDemand, ItemStack.EMPTY);
        filtering.removeFilter(oldFluid);
        filtering.removeFilter(oldDemand);
        lastFacing = facing;
        filtering.updateFilterPresence();
        filtering.setFilter(fluidSide(getBlockState()), fluid);
        filtering.setFilter(demandSide(getBlockState()), demand);
        stockTimer = 0;
    }

    // --- settings ---

    public int maxRate() {
        return getBlockState().getBlock() instanceof SmartPumpBlock block ? block.maxRate() : SmartPumpBlock.BASE_RATE;
    }

    public boolean isInvert() {
        return invert;
    }

    public RedstoneMode getRedstoneMode() {
        return redstoneMode;
    }

    public int getFlowLimit() {
        return flowLimit;
    }

    public int getMeterBatch() {
        return meterBatch;
    }

    public int getDemandTarget() {
        return demandTarget;
    }

    @Nullable
    public UUID getNetwork() {
        return network;
    }

    public int getMeterRemaining() {
        return meterRemaining;
    }

    /** Last measured network stock of the demand item (synced), -1 when unknown. */
    public int getNetworkStock() {
        return networkStock;
    }

    public SmartPumpMode getMode() {
        return mode == null ? SmartPumpMode.NORMAL : mode.get();
    }

    /** The fluid filter item (empty: any fluid). */
    public ItemStack getFluidFilter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter(fluidSide(getBlockState()));
    }

    /** The Stock Demand item filter. */
    public ItemStack getDemandFilter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter(demandSide(getBlockState()));
    }

    public int getDisplayedRate() {
        return displayedRate;
    }

    @Override
    public boolean isPumping() {
        return pumping;
    }

    /** Whether the player's click landed on one of the pump's value boxes (filter, demand slot, mode). */
    public boolean hitsValueBox(BlockHitResult hit) {
        if (level == null || filtering == null)
            return false;
        FilteringBehaviour sub = filtering.get(hit.getDirection());
        if (sub != null && sub.isActive() && filtering.testHit(level, worldPosition, hit.getDirection(), hit.getLocation()))
            return true;
        return mode != null && mode.testHit(hit.getLocation());
    }

    /** Server: the settings screen's numbers (already validated by the packet handler). */
    public void applySettings(boolean invert, RedstoneMode redstone, int flowLimit, int meterBatch, int demandTarget) {
        this.invert = invert;
        this.redstoneMode = redstone;
        this.flowLimit = Mth.clamp(flowLimit, 1, maxRate());
        this.meterBatch = Mth.clamp(meterBatch, 1, MAX_METER_BATCH);
        this.demandTarget = Mth.clamp(demandTarget, 1, MAX_DEMAND_TARGET);
        stockTimer = 0;
        setChanged();
        sendData();
        if (level != null && !level.isClientSide)
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
    }

    /** Server: a Stock Link tuned item was placed or clicked. */
    public void tune(@Nullable UUID network) {
        this.network = network;
        stockTimer = 0;
        setChanged();
        sendData();
    }

    // --- SmartPumpControl ---

    @Override
    public boolean allowsFluid(FluidStack fluid) {
        if (fluid.isEmpty() || filtering == null)
            return true;
        FilteringBehaviour filter = filtering.get(fluidSide(getBlockState()));
        if (filter == null || filter.getFilter().isEmpty())
            return true;
        return filter.test(fluid) != invert;
    }

    @Override
    public int flowBudget() {
        return pumping ? flowBudget : 0;
    }

    @Override
    public void onFluidMoved(int amount) {
        if (amount <= 0)
            return;
        window[windowIndex] += amount;
        windowSum += amount;
        if (flowBudget != Integer.MAX_VALUE)
            flowBudget = Math.max(0, flowBudget - amount);
        if (getMode() == SmartPumpMode.METERED && meterRemaining > 0) {
            meterRemaining = Math.max(0, meterRemaining - amount);
            setChanged();
            if (meterRemaining == 0 && level != null)
                SmartPumps.METERED_TRIGGER.get().triggerNear(level, worldPosition);
        }
    }

    // --- ticking ---

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        syncFacing();
        if (level.isClientSide)
            return;

        // The rate window: this tick's slot starts empty.
        windowIndex = (windowIndex + 1) % WINDOW;
        windowSum -= window[windowIndex];
        window[windowIndex] = 0;

        boolean powered = level.hasNeighborSignal(worldPosition);
        SmartPumpMode current = getMode();
        if (lastPowered >= 0 && powered && lastPowered == 0 && current == SmartPumpMode.METERED) {
            meterRemaining = (int) Math.min((long) meterRemaining + meterBatch, Integer.MAX_VALUE / 2);
            setChanged();
        }
        lastPowered = powered ? 1 : 0;

        if (current == SmartPumpMode.STOCK_DEMAND) {
            if (--stockTimer <= 0) {
                stockTimer = STOCK_INTERVAL;
                checkStock();
            }
        } else if (stockKnown || networkStock != -1) {
            stockKnown = false;
            stockBelow = false;
            networkStock = -1;
            demandPending = false;
        }

        boolean shouldPump = computePumping(current, powered);
        if (shouldPump != pumping) {
            pumping = shouldPump;
            if (pumping && demandPending && current == SmartPumpMode.STOCK_DEMAND)
                SmartPumps.DEMAND_TRIGGER.get().triggerNear(level, worldPosition);
            demandPending = false;
            updatePressureChange();
            setChanged();
            sendData();
        }

        flowBudget = !pumping ? 0 : switch (current) {
            case LIMITED -> flowLimit;
            case METERED -> meterRemaining;
            default -> Integer.MAX_VALUE;
        };

        if (++syncTimer >= SYNC_INTERVAL) {
            syncTimer = 0;
            int rate = (windowSum + WINDOW - 1) / WINDOW;
            boolean changed = false;
            if (rate != displayedRate) {
                displayedRate = rate;
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                changed = true;
            }
            if (meterRemaining != syncedRemaining || networkStock != syncedStock) {
                syncedRemaining = meterRemaining;
                syncedStock = networkStock;
                changed = true;
            }
            if (changed)
                sendData();
        }
    }

    private boolean computePumping(SmartPumpMode current, boolean powered) {
        return switch (current) {
            case NORMAL, LIMITED -> redstoneMode.allows(powered);
            case METERED -> meterRemaining > 0;
            case STOCK_DEMAND -> network != null && !getDemandFilter().isEmpty() && redstoneMode.allows(powered) && stockBelow;
        };
    }

    private void checkStock() {
        FilteringBehaviour demand = filtering == null ? null : filtering.get(demandSide(getBlockState()));
        if (network == null || demand == null || demand.getFilter().isEmpty()) {
            networkStock = -1;
            stockBelow = false;
            stockKnown = false;
            return;
        }
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        int total = FluidStock.itemsMatching(summary, demand::test);
        networkStock = total;
        boolean below = total < demandTarget;
        if (below && !stockBelow && stockKnown)
            demandPending = true;
        stockBelow = below;
        stockKnown = true;
    }

    // --- saving ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Invert", invert);
        tag.putInt("RedstoneMode", redstoneMode.ordinal());
        tag.putInt("FlowLimit", flowLimit);
        tag.putInt("MeterBatch", meterBatch);
        tag.putInt("DemandTarget", demandTarget);
        tag.putInt("MeterRemaining", meterRemaining);
        if (network != null)
            tag.putUUID("Freq", network);
        tag.putBoolean("Pumping", pumping);
        tag.putInt("Rate", displayedRate);
        tag.putInt("Stock", networkStock);
        if (!clientPacket)
            tag.putInt("LastPowered", lastPowered);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        // A flipped pump's filters are re-sided before the synced data lands on the new sides.
        syncFacing();
        super.read(tag, registries, clientPacket);
        invert = tag.getBoolean("Invert");
        redstoneMode = tag.contains("RedstoneMode") ? RedstoneMode.byOrdinal(tag.getInt("RedstoneMode")) : RedstoneMode.IGNORE;
        flowLimit = tag.contains("FlowLimit") ? Mth.clamp(tag.getInt("FlowLimit"), 1, maxRate()) : Math.max(1, maxRate() / 2);
        meterBatch = tag.contains("MeterBatch") ? Mth.clamp(tag.getInt("MeterBatch"), 1, MAX_METER_BATCH) : 1000;
        demandTarget = tag.contains("DemandTarget") ? Mth.clamp(tag.getInt("DemandTarget"), 1, MAX_DEMAND_TARGET) : 64;
        meterRemaining = Math.max(0, tag.getInt("MeterRemaining"));
        network = tag.hasUUID("Freq") ? tag.getUUID("Freq") : null;
        pumping = !tag.contains("Pumping") || tag.getBoolean("Pumping");
        displayedRate = tag.getInt("Rate");
        networkStock = tag.contains("Stock") ? tag.getInt("Stock") : -1;
        if (!clientPacket)
            lastPowered = tag.contains("LastPowered") ? tag.getInt("LastPowered") : -1;
    }

    // --- goggles ---

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        SmartPumpMode current = getMode();
        tooltip.add(line("goggles.mode", Component.translatable(current.getTranslationKey()).withStyle(ChatFormatting.AQUA)));
        ItemStack filter = getFluidFilter();
        tooltip.add(line("goggles.filter", filter.isEmpty()
            ? Component.translatable(K + "goggles.any").withStyle(ChatFormatting.WHITE)
            : filterName(filter).copy().withStyle(ChatFormatting.WHITE)));
        if (!filter.isEmpty() && invert)
            tooltip.add(line("goggles.invert", Component.translatable(K + "goggles.inverted").withStyle(ChatFormatting.GOLD)));
        if (current != SmartPumpMode.METERED)
            tooltip.add(line("goggles.redstone", Component.translatable(redstoneMode.langKey()).withStyle(ChatFormatting.WHITE)));
        tooltip.add(line("goggles.rate", pumping
            ? Component.translatable(K + "rate", displayedRate).withStyle(ChatFormatting.GREEN)
            : Component.translatable(K + "label.stopped").withStyle(ChatFormatting.RED)));
        switch (current) {
            case LIMITED -> tooltip.add(line("goggles.limit",
                Component.translatable(K + "rate", flowLimit).withStyle(ChatFormatting.WHITE)));
            case METERED -> {
                tooltip.add(line("goggles.batch", Component.translatable(K + "goggles.mb", meterBatch).withStyle(ChatFormatting.WHITE)));
                tooltip.add(line("goggles.remaining",
                    Component.translatable(K + "goggles.mb", meterRemaining).withStyle(ChatFormatting.WHITE)));
            }
            case STOCK_DEMAND -> {
                ItemStack demand = getDemandFilter();
                if (network == null)
                    tooltip.add(line("goggles.demand", Component.translatable(K + "goggles.untuned").withStyle(ChatFormatting.RED)));
                else if (demand.isEmpty())
                    tooltip.add(line("goggles.demand", Component.translatable(K + "goggles.no_item").withStyle(ChatFormatting.RED)));
                else {
                    tooltip.add(line("goggles.demand", demand.getHoverName().copy().withStyle(ChatFormatting.WHITE)));
                    tooltip.add(line("goggles.stock", Component.literal(networkStock < 0 ? "?" : String.valueOf(networkStock))
                        .withStyle(networkStock >= 0 && networkStock < demandTarget ? ChatFormatting.GOLD : ChatFormatting.GREEN)
                        .append(Component.literal(" / " + demandTarget).withStyle(ChatFormatting.GRAY))));
                }
            }
            default -> {}
        }
        return true;
    }

    private static MutableComponent line(String key, Component value) {
        return Component.literal("    ").append(Component.translatable(K + key).withStyle(ChatFormatting.GRAY)).append(" ").append(value);
    }

    /** What a fluid filter slot holds, by name: the fluid inside a container item, otherwise the item's own name. */
    public static Component filterName(ItemStack stack) {
        if (stack.isEmpty())
            return Component.translatable(K + "goggles.any");
        if (!(stack.getItem() instanceof FilterItem)) {
            IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
            if (handler != null)
                for (int tank = 0; tank < handler.getTanks(); tank++) {
                    FluidStack fluid = handler.getFluidInTank(tank);
                    if (!fluid.isEmpty())
                        return fluid.getHoverName();
                }
        }
        return stack.getHoverName();
    }

    // --- value box positions ---

    /** The two filter slots on the output flange: fluid filter on one side, Stock Demand item on the other. */
    private static class FilterSlot extends ValueBoxTransform.Sided {

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = facingOf(state);
            Direction side = getSide();
            if (side == fluidSide(state))
                return SmartPumpGeometry.toWorld(SmartPumpGeometry.FILTER_POINT, facing);
            if (side == demandSide(state))
                return SmartPumpGeometry.toWorld(SmartPumpGeometry.DEMAND_POINT, facing);
            return null;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return Vec3.ZERO;
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction == fluidSide(state) || direction == demandSide(state);
        }
    }

    /** The mode box: the output flange's model east face. */
    private static class ModeSlot extends ValueBoxTransform {

        private static final Vec3 POINT = new Vec3(14, 14.5, 8);

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return SmartPumpGeometry.toWorld(POINT, facingOf(state));
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            Direction side = SmartPumpGeometry.toWorld(Direction.EAST, facingOf(state));
            float yRot = AngleHelper.horizontalAngle(side) + 180;
            float xRot = side == Direction.UP ? 90 : side == Direction.DOWN ? 270 : 0;
            TransformStack.of(ms).rotateYDegrees(yRot).rotateXDegrees(xRot);
        }
    }
}
