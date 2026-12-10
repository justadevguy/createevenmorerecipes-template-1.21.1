package com.more_recipes.even_more_recipes.fluids.oxyburner;

import java.util.List;

import com.more_recipes.even_more_recipes.bulk_processing.BulkFanTypes;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fluids.FluidExpansionAdvancements;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Oxy-Hydrogen Burner (F7). Two fill-only 4000 mB tanks (Dry Hydrogen, Liquid Oxygen), two cylinder slots (any item
 * with a fluid handler that holds one of the two, drained into the matching tank at {@value #CYLINDER_RATE} mB per
 * {@value #CYLINDER_TICKS} ticks) and two Ceramic Nozzle slots. It is lit while it is not powered, both nozzles are
 * fitted and it has fuel: every {@value #BURN_TICKS} ticks it burns {@value #HYDROGEN_PER_BURN} mB Dry Hydrogen and
 * {@value #OXYGEN_PER_BURN} mB Liquid Oxygen (paid when the burn starts). Each nozzle takes 1 damage per
 * {@value #WEAR_TICKS} lit ticks and breaks at full wear. Lit = SEETHING + ULTRA.
 */
public class OxyBurnerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK = 4000;
    public static final int BURN_TICKS = 20;
    public static final int HYDROGEN_PER_BURN = 40;
    public static final int OXYGEN_PER_BURN = 5;
    public static final int WEAR_TICKS = 100;
    public static final int CYLINDER_RATE = 100;
    public static final int CYLINDER_TICKS = 10;

    public final FluidTank hydrogenTank;
    public final FluidTank oxygenTank;
    public final ItemStackHandler cylinders;
    public final ItemStackHandler nozzles;
    private final IFluidHandler fluidHandler = new BurnerFluids();
    private final IItemHandler itemHandler = new InsertOnly();

    private int burnLeft;
    private int wear;
    private boolean powered;
    private boolean dirty;

    public OxyBurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        hydrogenTank = new FluidTank(TANK, s -> s.getFluid() == ExpansionFluids.DRY_HYDROGEN.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        oxygenTank = new FluidTank(TANK, s -> s.getFluid() == ExpansionFluids.LIQUID_OXYGEN.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        cylinders = new ItemStackHandler(2) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return holdsBurnerFluid(stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        nozzles = new ItemStackHandler(2) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(ExpansionItems.CERAMIC_NOZZLE.get());
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public boolean isBurning() {
        return burnLeft > 0;
    }

    /** True if the stack exposes a fluid handler that holds Dry Hydrogen or Liquid Oxygen it can give back (a bucket cannot, so it is filled from instead). */
    public static boolean holdsBurnerFluid(ItemStack stack) {
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            return false;
        for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack held = handler.getFluidInTank(i);
            if (isBurnerFluid(held) && !handler.drain(new FluidStack(held.getFluid(), 1), IFluidHandler.FluidAction.SIMULATE).isEmpty())
                return true;
        }
        return false;
    }

    private static boolean isBurnerFluid(FluidStack stack) {
        return !stack.isEmpty() && (stack.getFluid() == ExpansionFluids.DRY_HYDROGEN.source().get()
            || stack.getFluid() == ExpansionFluids.LIQUID_OXYGEN.source().get());
    }

    /** Puts a stack in the first slot that takes it (cylinder, then nozzle) and returns what is left. */
    public ItemStack insert(ItemStack stack) {
        if (stack.is(ExpansionItems.CERAMIC_NOZZLE.get())) {
            for (int i = 0; i < nozzles.getSlots() && !stack.isEmpty(); i++)
                stack = nozzles.insertItem(i, stack, false);
            return stack;
        }
        for (int i = 0; i < cylinders.getSlots() && !stack.isEmpty(); i++)
            stack = cylinders.insertItem(i, stack, false);
        return stack;
    }

    /** Takes out the last cylinder, else the last nozzle. */
    public ItemStack takeBack() {
        for (int i = cylinders.getSlots() - 1; i >= 0; i--) {
            if (!cylinders.getStackInSlot(i).isEmpty())
                return cylinders.extractItem(i, 1, false);
        }
        for (int i = nozzles.getSlots() - 1; i >= 0; i--) {
            if (!nozzles.getStackInSlot(i).isEmpty())
                return nozzles.extractItem(i, 1, false);
        }
        return ItemStack.EMPTY;
    }

    public boolean hasNozzles() {
        for (int i = 0; i < nozzles.getSlots(); i++) {
            if (nozzles.getStackInSlot(i).isEmpty())
                return false;
        }
        return true;
    }

    public boolean hasFuel() {
        return hydrogenTank.getFluidAmount() >= HYDROGEN_PER_BURN && oxygenTank.getFluidAmount() >= OXYGEN_PER_BURN;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        powered = level.hasNeighborSignal(worldPosition);
        if (level.getGameTime() % CYLINDER_TICKS == 0)
            drainCylinders();
        boolean canRun = !powered && hasNozzles();
        if (!canRun) {
            burnLeft = 0;
            wear = 0;
        } else {
            if (burnLeft > 0)
                burnLeft--;
            if (burnLeft <= 0 && hasFuel()) {
                hydrogenTank.drain(HYDROGEN_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
                oxygenTank.drain(OXYGEN_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
                burnLeft = BURN_TICKS;
            }
            if (burnLeft > 0 && ++wear >= WEAR_TICKS) {
                wear = 0;
                wearNozzles();
            }
        }
        boolean wasLit = getBlockState().getValue(ExtremeBlazeBurnerBlock.ULTRA);
        setLit(burnLeft > 0);
        if (burnLeft > 0 && !wasLit)
            FluidExpansionAdvancements.OXY_HYDROGEN.get().triggerNear(level, worldPosition);
        if (burnLeft > 0 && level.getGameTime() % FAN_SCAN_TICKS == 0 && fluxingFanThrough())
            FluidExpansionAdvancements.BLAZESTEEL_BY_TORCH.get().triggerNear(level, worldPosition);
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void wearNozzles() {
        for (int i = 0; i < nozzles.getSlots(); i++) {
            ItemStack nozzle = nozzles.getStackInSlot(i);
            if (nozzle.isEmpty())
                continue;
            int wear = level == null ? 1 : com.more_recipes.even_more_recipes.maintenance.MachineBuffs.wearDamage(this, 1, level.random); // Maintenance Cutting Fluid
            if (wear <= 0)
                continue;
            nozzle.setDamageValue(nozzle.getDamageValue() + wear);
            if (nozzle.getDamageValue() >= nozzle.getMaxDamage())
                nozzles.setStackInSlot(i, ItemStack.EMPTY);
        }
        dirty = true;
        setChanged();
    }

    private void drainCylinders() {
        for (int i = 0; i < cylinders.getSlots(); i++) {
            ItemStack stack = cylinders.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
            if (handler == null)
                continue;
            drainInto(handler, hydrogenTank, ExpansionFluids.DRY_HYDROGEN.source().get());
            drainInto(handler, oxygenTank, ExpansionFluids.LIQUID_OXYGEN.source().get());
            ItemStack container = handler.getContainer();
            if (container != stack)
                cylinders.setStackInSlot(i, container);
        }
    }

    private static void drainInto(IFluidHandlerItem from, FluidTank tank, net.minecraft.world.level.material.Fluid fluid) {
        int want = Math.min(CYLINDER_RATE, tank.getSpace());
        if (want <= 0)
            return;
        FluidStack taken = from.drain(new FluidStack(fluid, want), IFluidHandler.FluidAction.EXECUTE);
        if (!taken.isEmpty())
            tank.fill(taken, IFluidHandler.FluidAction.EXECUTE);
    }

    /** How often a lit burner looks for a fan blowing a Bulk Fluxing current through it (advancement only). */
    private static final int FAN_SCAN_TICKS = 40;
    private static final int FAN_SCAN_RANGE = 24;

    /**
     * Whether an air current source within {@value #FAN_SCAN_RANGE} blocks on any axis blows (or pulls) through this
     * burner while the burner is a Bulk Fluxing catalyst. Only asked every {@value #FAN_SCAN_TICKS} ticks while lit.
     */
    private boolean fluxingFanThrough() {
        if (FanProcessingType.getAt(level, worldPosition) != BulkFanTypes.FLUXING.get()
            || level.getNearestPlayer(worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, 16, false) == null)
            return false;
        for (Direction d : Direction.values()) {
            for (int k = 1; k <= FAN_SCAN_RANGE; k++) {
                BlockPos at = worldPosition.relative(d, k);
                if (!level.isLoaded(at))
                    break;
                if (level.getBlockEntity(at) instanceof IAirCurrentSource source) {
                    AirCurrent current = source.getAirCurrent();
                    if (current != null && source.getAirflowOriginSide() == d.getOpposite() && current.maxDistance >= k - 0.5f)
                        return true;
                    break;
                }
            }
        }
        return false;
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof OxyBurnerBlock))
            return;
        HeatLevel want = lit ? HeatLevel.SEETHING : HeatLevel.NONE;
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != want || state.getValue(ExtremeBlazeBurnerBlock.ULTRA) != lit)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, want)
                .setValue(ExtremeBlazeBurnerBlock.ULTRA, lit), 3);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, cylinders);
        ItemHelper.dropContents(level, worldPosition, nozzles);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("BurnLeft", burnLeft);
        compound.putInt("Wear", wear);
        compound.putBoolean("Powered", powered);
        compound.put("Hydrogen", hydrogenTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Oxygen", oxygenTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Cylinders", cylinders.serializeNBT(registries));
        compound.put("Nozzles", nozzles.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        burnLeft = compound.getInt("BurnLeft");
        wear = compound.getInt("Wear");
        powered = compound.getBoolean("Powered");
        hydrogenTank.readFromNBT(registries, compound.getCompound("Hydrogen"));
        oxygenTank.readFromNBT(registries, compound.getCompound("Oxygen"));
        cylinders.deserializeNBT(registries, compound.getCompound("Cylinders"));
        nozzles.deserializeNBT(registries, compound.getCompound("Nozzles"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component state = burnLeft > 0 ? Component.translatable("createevenmorerecipes.oxy_burner.lit").withStyle(ChatFormatting.AQUA)
            : powered ? Component.translatable("createevenmorerecipes.oxy_burner.powered").withStyle(ChatFormatting.RED)
            : !hasNozzles() ? Component.translatable("createevenmorerecipes.oxy_burner.no_nozzles").withStyle(ChatFormatting.RED)
            : Component.translatable("createevenmorerecipes.oxy_burner.no_fuel").withStyle(ChatFormatting.RED);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.oxy_burner.state", state))
            .withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < nozzles.getSlots(); i++) {
            ItemStack nozzle = nozzles.getStackInSlot(i);
            Component text = nozzle.isEmpty() ? Component.translatable("createevenmorerecipes.oxy_burner.nozzle_empty")
                : Component.translatable("createevenmorerecipes.oxy_burner.nozzle_wear",
                    nozzle.getMaxDamage() - nozzle.getDamageValue(), nozzle.getMaxDamage());
            tooltip.add(Component.literal("    ").append(text).withStyle(ChatFormatting.GRAY));
        }
        com.more_recipes.even_more_recipes.maintenance.MachineBuffs.addGoggleLines(this, tooltip); // Maintenance buffs
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Two tanks: [0] Dry Hydrogen, [1] Liquid Oxygen. Fill only. */
    private class BurnerFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? hydrogenTank.getFluid() : oxygenTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? hydrogenTank.isFluidValid(stack) : tank == 1 && oxygenTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (hydrogenTank.isFluidValid(resource))
                return hydrogenTank.fill(resource, action);
            return oxygenTank.isFluidValid(resource) ? oxygenTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    /** Slots 0-1 cylinders, 2-3 nozzles; automation can insert but never extract. */
    private class InsertOnly implements IItemHandler {

        @Override
        public int getSlots() {
            return 4;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < 2 ? cylinders.getStackInSlot(slot) : nozzles.getStackInSlot(slot - 2);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < 2 ? cylinders.insertItem(slot, stack, simulate) : nozzles.insertItem(slot - 2, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < 2 ? cylinders.isItemValid(slot, stack) : nozzles.isItemValid(slot - 2, stack);
        }
    }
}
