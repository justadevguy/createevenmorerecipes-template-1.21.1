package com.more_recipes.even_more_recipes.fluids.thermal_store;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarReceiverBlock;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * One block of a Molten Salt Thermal Store: a vertical column of 1x1 blocks joined by Create's
 * {@link ConnectivityHandler} (like the Gasometer), each adding {@value #PER_BLOCK} mB of Molten Salt, 1 to
 * {@value #MAX_HEIGHT} high. The controller (the lowest block) owns the tank, a one-slot Salt input and a 9-slot
 * extract-only Salt buffer; every block exposes them through its capabilities.
 * <p>
 * <b>Discharge.</b> The TOP block is a heat source for the block above it. Every {@value #CHECK_INTERVAL} ticks the
 * controller looks at that block: a {@link HeatDemander} (Crucible, Glass Tank Furnace, ...) or a Basin that is waiting
 * for Heated or Superheated heat makes the store "serve": the top block's {@code HEAT_LEVEL} becomes SEETHING
 * (Superheated, which also serves Heated) and every {@value #DRAIN_INTERVAL} ticks of work {@value #DRAIN_MB} mB of Molten
 * Salt are drained. Every {@value #MB_PER_SALT} mB drained leave 1 Salt in the buffer (lost when the buffer is full).
 * It never heats a boiler. With less than {@value #DRAIN_MB} mB it stops serving.
 * <p>
 * <b>Charging.</b> Every {@value #CHARGE_INTERVAL} ticks, if a Solar Receiver that is receiving (its heat is not NONE)
 * touches any block of the column, or the block below the column is a Superheated heat source, 1 Salt from the input slot
 * is melted into {@value #MB_PER_SALT} mB of Molten Salt (only if it fits).
 */
public class ThermalStoreBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid, IHaveGoggleInformation {

    public static final int PER_BLOCK = 16000;
    public static final int MAX_HEIGHT = 8;
    public static final int DRAIN_MB = 10;
    public static final int DRAIN_INTERVAL = 60;
    public static final int CHECK_INTERVAL = 20;
    public static final int MB_PER_SALT = 250;
    public static final int CHARGE_INTERVAL = 40;
    public static final int BUFFER_SLOTS = 9;

    /** A tank that only holds Molten Salt and tells its owner when the contents change. */
    private final FluidTank tank;
    public final ItemStackHandler saltInput = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isSalt(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncDirty = true;
        }
    };
    public final ItemStackHandler buffer = new ItemStackHandler(BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncDirty = true;
        }
    };
    private final IItemHandler itemHandler = new StoreItems();

    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int height = 1;
    private boolean syncDirty;
    private int lastComparator = -1;

    // Controller state.
    private boolean serving;
    private boolean charging;
    private int workTicks;
    private int checkCooldown;
    private int chargeCooldown;
    private int drainedMb;

    /** Client: the fluid's smoothed fill (0 to 1) this tick and the last. */
    public float renderFill, lastRenderFill;

    public ThermalStoreBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(PER_BLOCK, stack -> stack.getFluid() == ExpansionFluids.MOLTEN_SALT.source().get()) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                syncDirty = true;
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public static boolean isSalt(ItemStack stack) {
        return stack.is(ExpansionItems.SALT.get());
    }

    /** The fluid handler of the whole column (what every block of it exposes). */
    @Nullable
    public IFluidHandler fluidHandler() {
        ThermalStoreBlockEntity ctrl = getControllerBE();
        return ctrl == null ? null : ctrl.tank;
    }

    /** The salt input and buffer of the whole column. */
    @Nullable
    public IItemHandler itemHandler() {
        ThermalStoreBlockEntity ctrl = getControllerBE();
        return ctrl == null ? null : ctrl.itemHandler;
    }

    public float fillRatio() {
        return tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() / (float) tank.getCapacity();
    }

    public int totalCapacity() {
        return height * PER_BLOCK;
    }

    public int amount() {
        return tank.getFluidAmount();
    }

    public int percent() {
        return (int) (tank.getFluidAmount() * 100L / Math.max(1, tank.getCapacity()));
    }

    public FluidStack fluid() {
        return tank.getFluid();
    }

    public boolean isServing() {
        return serving;
    }

    public boolean isCharging() {
        return charging;
    }

    public int bufferedSalt() {
        int count = 0;
        for (int slot = 0; slot < buffer.getSlots(); slot++)
            count += buffer.getStackInSlot(slot).getCount();
        return count;
    }

    // ---- multiblock ----------------------------------------------------------------------------------------------

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level == null || level.isClientSide() || !isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            removeController(true);
            lastKnownPos = worldPosition;
            return;
        }
        if (updateConnectivity)
            updateConnectivity();
        if (level.isClientSide) {
            if (isController()) {
                lastRenderFill = renderFill;
                renderFill += (fillRatio() - renderFill) * 0.15f;
            }
            return;
        }
        if (!isController())
            return;
        chargeTick();
        serveTick();
        if (syncDirty && level.getGameTime() % 10 == Math.floorMod(worldPosition.hashCode(), 10)) {
            syncDirty = false;
            sendData();
            int comparator = Mth.lerpDiscrete(fillRatio(), 0, 15);
            if (comparator != lastComparator) {
                lastComparator = comparator;
                Block block = getBlockState().getBlock();
                for (int y = 0; y < height; y++)
                    level.updateNeighbourForOutputSignal(worldPosition.above(y), block);
            }
        }
    }

    // ---- discharge -----------------------------------------------------------------------------------------------

    private BlockPos topPos() {
        return worldPosition.above(height - 1);
    }

    private void serveTick() {
        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            setServing(tank.getFluidAmount() >= DRAIN_MB && hasDemand());
        }
        if (!serving) {
            workTicks = 0;
            return;
        }
        if (++workTicks >= DRAIN_INTERVAL) {
            workTicks = 0;
            FluidStack drained = tank.drain(DRAIN_MB, IFluidHandler.FluidAction.EXECUTE);
            drainedMb += drained.getAmount();
            while (drainedMb >= MB_PER_SALT) {
                drainedMb -= MB_PER_SALT;
                // A full buffer loses the salt (the salt cost is the price of the heat).
                ItemHandlerHelper.insertItemStacked(buffer, new ItemStack(ExpansionItems.SALT.get()), false);
            }
            if (tank.getFluidAmount() < DRAIN_MB)
                setServing(false);
            setChanged();
        }
    }

    /** True if the block above the column waits for Heated or Superheated heat (a machine, or a Basin with a recipe). */
    private boolean hasDemand() {
        BlockPos top = topPos();
        HeatCondition demand;
        BlockEntity above = level.getBlockEntity(top.above());
        if (above instanceof HeatDemander machine)
            demand = machine.heatDemand();
        else
            demand = HeatDemand.required(level, top);
        return demand == HeatCondition.HEATED || demand == HeatCondition.SUPERHEATED;
    }

    private void setServing(boolean value) {
        if (serving != value) {
            serving = value;
            syncDirty = true;
        }
        setTopHeat(value ? HeatLevel.SEETHING : HeatLevel.NONE);
    }

    private void setTopHeat(HeatLevel heat) {
        BlockPos top = topPos();
        BlockState state = level.getBlockState(top);
        if (state.getBlock() instanceof ThermalStoreBlock && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != heat)
            level.setBlock(top, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }

    // ---- charging ------------------------------------------------------------------------------------------------

    private void chargeTick() {
        if (chargeCooldown-- > 0)
            return;
        chargeCooldown = CHARGE_INTERVAL - 1;
        boolean was = charging;
        charging = false;
        if (!saltInput.getStackInSlot(0).isEmpty() && tank.getSpace() >= MB_PER_SALT && hasChargeSource()) {
            saltInput.extractItem(0, 1, false);
            tank.fill(new FluidStack(ExpansionFluids.MOLTEN_SALT.source().get(), MB_PER_SALT), IFluidHandler.FluidAction.EXECUTE);
            charging = true;
        }
        if (was != charging)
            syncDirty = true;
    }

    /** A Solar Receiver that is receiving touching the column, or a Superheated heat source under it. */
    private boolean hasChargeSource() {
        if (BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below())) == HeatLevel.SEETHING)
            return true;
        for (int y = 0; y < height; y++) {
            BlockPos pos = worldPosition.above(y);
            for (Direction dir : Direction.values()) {
                // The blocks above and below inside the column are the store itself.
                if ((dir == Direction.UP && y < height - 1) || (dir == Direction.DOWN && y > 0))
                    continue;
                BlockState neighbour = level.getBlockState(pos.relative(dir));
                if (neighbour.getBlock() instanceof SolarReceiverBlock
                    && neighbour.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE)
                    return true;
            }
        }
        return false;
    }

    // ---- multiblock plumbing -------------------------------------------------------------------------------------

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    @SuppressWarnings("unchecked")
    @Override
    public ThermalStoreBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof ThermalStoreBlockEntity s ? s : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        if (!keepContents)
            applyTankSize(1);
        controller = null;
        height = 1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof ThermalStoreBlock)
            level.setBlock(worldPosition, state.setValue(ThermalStoreBlock.PART, ThermalStoreBlock.Part.SINGLE)
                .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE), Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        serving = false;
        checkCooldown = 0;
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    private void applyTankSize(int blocks) {
        tank.setCapacity(blocks * PER_BLOCK);
        int overflow = tank.getFluidAmount() - tank.getCapacity();
        if (overflow > 0)
            tank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
        // This block stops being a controller (the column merged into another): its items would be lost, so spill them.
        if (this.controller == null && !controller.equals(worldPosition) && level != null)
            dropItems();
        this.controller = controller;
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    /** Drops the salt input and the buffer into the world. */
    public void dropItems() {
        if (level == null || level.isClientSide)
            return;
        ItemHelper.dropContents(level, worldPosition, saltInput);
        ItemHelper.dropContents(level, worldPosition, buffer);
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof ThermalStoreBlock) {
            int baseY = (controller == null ? worldPosition : controller).getY();
            boolean bottom = worldPosition.getY() == baseY;
            boolean top = worldPosition.getY() == baseY + height - 1;
            ThermalStoreBlock.Part part = bottom && top ? ThermalStoreBlock.Part.SINGLE
                : bottom ? ThermalStoreBlock.Part.BOTTOM : top ? ThermalStoreBlock.Part.TOP : ThermalStoreBlock.Part.MIDDLE;
            // Every block starts cold again: the controller sets the new top block on its next check.
            BlockState next = state.setValue(ThermalStoreBlock.PART, part).setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE);
            if (!next.equals(state))
                level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        serving = false;
        checkCooldown = 0;
        lastComparator = -1;
        syncDirty = true;
        invalidateCapabilities();
        setChanged();
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        return MAX_HEIGHT;
    }

    @Override
    public int getMaxWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public void setWidth(int width) {}

    @Override
    public boolean hasTank() {
        return true;
    }

    @Override
    public int getTankSize(int tank) {
        return PER_BLOCK;
    }

    @Override
    public void setTankSize(int tank, int blocks) {
        applyTankSize(blocks);
    }

    @Override
    public IFluidTank getTank(int tank) {
        return this.tank;
    }

    @Override
    public FluidStack getFluid(int tank) {
        return this.tank.getFluid().copy();
    }

    @Override
    public AABB getRenderBoundingBox() {
        return isController() ? new AABB(worldPosition).expandTowards(0, height, 0) : super.getRenderBoundingBox();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    // ---- persistence -----------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController()) {
            height = Math.max(1, compound.getInt("Height"));
            tank.setCapacity(height * PER_BLOCK);
            tank.readFromNBT(registries, compound.getCompound("TankContent"));
            if (tank.getSpace() < 0)
                tank.drain(-tank.getSpace(), IFluidHandler.FluidAction.EXECUTE);
            saltInput.deserializeNBT(registries, compound.getCompound("SaltInput"));
            buffer.deserializeNBT(registries, compound.getCompound("Buffer"));
            serving = compound.getBoolean("Serving");
            charging = compound.getBoolean("Charging");
            workTicks = compound.getInt("WorkTicks");
            drainedMb = compound.getInt("DrainedMb");
            if (!clientPacket)
                renderFill = lastRenderFill = fillRatio();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController() && controller != null)
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        if (isController()) {
            compound.putInt("Height", height);
            compound.put("TankContent", tank.writeToNBT(registries, new CompoundTag()));
            compound.put("SaltInput", saltInput.serializeNBT(registries));
            compound.put("Buffer", buffer.serializeNBT(registries));
            compound.putBoolean("Serving", serving);
            compound.putBoolean("Charging", charging);
            compound.putInt("WorkTicks", workTicks);
            compound.putInt("DrainedMb", drainedMb);
        }
        super.write(compound, registries, clientPacket);
    }

    // ---- goggles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        ThermalStoreBlockEntity ctrl = getControllerBE();
        if (ctrl == null)
            return false;
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.molten_salt_thermal_store")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermal_store.size", ctrl.height)
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermal_store.stored",
            ctrl.amount(), ctrl.totalCapacity(), ctrl.percent()).withStyle(ChatFormatting.GOLD)));
        String state = ctrl.serving ? "discharging" : ctrl.charging ? "charging" : "idle";
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermal_store.status",
            Component.translatable("createevenmorerecipes.thermal_store.status." + state)).withStyle(
                ctrl.serving ? ChatFormatting.RED : ctrl.charging ? ChatFormatting.YELLOW : ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermal_store.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + (ctrl.serving ? "superheated" : "none")))
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.thermal_store.salt",
            ctrl.saltInput.getStackInSlot(0).getCount(), ctrl.bufferedSalt()).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    // ---- capabilities ----------------------------------------------------------------------------------------------

    /** Slot 0 is the Salt input (insert Salt only); slots 1 to 9 are the buffer (extract only). */
    private class StoreItems implements IItemHandler {
        @Override
        public int getSlots() {
            return 1 + BUFFER_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? saltInput.getStackInSlot(0) : buffer.getStackInSlot(slot - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? saltInput.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : buffer.extractItem(slot - 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? saltInput.getSlotLimit(0) : buffer.getSlotLimit(slot - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && saltInput.isItemValid(0, stack);
        }
    }
}
