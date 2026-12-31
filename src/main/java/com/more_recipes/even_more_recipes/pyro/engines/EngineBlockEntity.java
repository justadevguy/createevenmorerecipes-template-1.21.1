package com.more_recipes.even_more_recipes.pyro.engines;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.pyro.AshSource;
import com.more_recipes.even_more_recipes.pyro.OpenFireBlock;
import com.more_recipes.even_more_recipes.pyro.PyroFuels;
import com.more_recipes.even_more_recipes.pyro.upgrades.NitrousInjectorBlockEntity;
import com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The block entity of every Pyro engine (kind from the block, see {@link EngineKind}). A fuel unit starts when the last one is
 * spent and sets the RPM for its whole length (so a unit never flaps); a {@link ThrottleValveBlock} next to the engine scales the
 * RPM (and so the stress) and the speed the unit is used up. A Stirling Engine has no unit: its RPM follows the heat below,
 * looked up every 20 ticks. Redstone switches every engine off.
 */
public class EngineBlockEntity extends GeneratingKineticBlockEntity implements AshSource, HeatDemander, BuffHeater {

    /** The blaze fuels of the Rotary Engine spin it twice as fast. */
    public static final int BLAZE_FACTOR = 2;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final EngineKind kind;
    private final ItemStackHandler fuelSlot;
    private final FluidTank tank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;
    /** 4 for a Compressed engine (capacity, tank and fuel use; the Stirling Engine only doubles its capacity), else 1. */
    private final int factor;
    private boolean turbo;
    private boolean nitro;

    private int burnTime;
    private int unitRpm;
    private boolean powered;
    private float throttle = 1f;
    private float burnCarry;
    /** Stirling: the RPM the heat below allows (before the throttle). */
    private int heatRpm;
    /** Two-Stroke: nominal fuel ticks burnt since the Ash Pan last asked, and the fuel they came from. */
    private int ashTicks;
    private ItemStack lastFuel = ItemStack.EMPTY;
    private boolean dirty;

    public EngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        kind = state.getBlock() instanceof EngineBlock engine ? engine.kind() : EngineKind.STIRLING;
        factor = state.getBlock() instanceof EngineBlock engine && engine.compressed() ? PyroEngines.COMPRESSED_FACTOR : 1;
        fuelSlot = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return EngineKind.SLOT_LIMIT;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return kind.itemFuel() && isFuelItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        tank = new FluidTank(Math.max(1, kind.tankSize() * factor), stack -> isFuelFluid(kind, stack)) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new InsertOnlyItemHandler(fuelSlot);
        fluidHandler = OneTankFluidHandler.fillOnly(tank);
    }

    // ---- Fuels --------------------------------------------------------------------------------------------------

    /** An item the Two-Stroke Engine burns: it has a burn time and leaves no container behind (not a lava bucket). */
    public static boolean isFuelItem(ItemStack stack) {
        return !stack.isEmpty() && !stack.hasCraftingRemainingItem() && PyroFuels.burnTime(stack) > 0;
    }

    public static boolean isGas(FluidStack stack) {
        return !stack.isEmpty() && GasTurbineBlockEntity.isFuelGas(stack);
    }

    public static boolean isLiquidFuel(FluidStack stack) {
        return !stack.isEmpty() && CombustionFluidFuel.fuelFor(stack) != null;
    }

    public static boolean isFuelFluid(EngineKind kind, FluidStack stack) {
        return switch (kind) {
            case GAS -> isGas(stack);
            case ROTARY -> isLiquidFuel(stack);
            case COGENERATION -> isGas(stack) || isLiquidFuel(stack);
            default -> false;
        };
    }

    public EngineKind kind() { return kind; }
    public IItemHandler itemHandler() { return kind.itemFuel() ? itemHandler : null; }
    public IFluidHandler fluidHandler() { return kind.hasTank() ? fluidHandler : null; }
    public ItemStackHandler fuelSlot() { return fuelSlot; }
    public FluidTank tank() { return tank; }
    public boolean isPowered() { return powered; }
    public float throttle() { return throttle; }

    public boolean isRunning() {
        if (powered)
            return false;
        return kind == EngineKind.STIRLING ? heatRpm > 0 : burnTime > 0;
    }

    /** The RPM the shaft turns at: 0 when off, else the unit's (or the heat's) RPM scaled by the throttle. */
    public int currentRpm() {
        if (!isRunning())
            return 0;
        int base = kind == EngineKind.STIRLING ? heatRpm : unitRpm;
        float boosted = base * throttle * (nitro ? PyroUpgrades.NITRO_RPM : 1);
        return Math.min(AllConfigs.server().kinetics.maxRotationSpeed.get(), Math.max(1, Math.round(boosted)));
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = super.calculateAddedStressCapacity() * (turbo ? PyroUpgrades.TURBO_CAPACITY : 1);
        lastCapacityProvided = capacity;
        return capacity;
    }

    private int fuelFactor() {
        return factor * (turbo ? PyroUpgrades.TURBO_FUEL : 1);
    }

    /** Turbocharger and Nitrous Injector on any face (fuel engines only). Returns whether either changed. */
    private boolean readUpgrades() {
        boolean nowTurbo = false;
        boolean nowNitro = false;
        for (Direction dir : Direction.values()) {
            BlockPos at = worldPosition.relative(dir);
            if (level.getBlockState(at).is(PyroUpgrades.TURBOCHARGER.get()))
                nowTurbo = true;
            else if (!nowNitro && !powered && burnTime > 0 && level.getBlockEntity(at) instanceof NitrousInjectorBlockEntity injector)
                nowNitro = injector.boost();
        }
        boolean turboChanged = nowTurbo != turbo;
        boolean changed = turboChanged || nowNitro != nitro;
        turbo = nowTurbo;
        nitro = nowNitro;
        if (turboChanged && hasNetwork())
            notifyStressCapacityChange(calculateAddedStressCapacity());
        return changed;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof EngineBlock))
            return 0;
        return convertToDirection(currentRpm(), getBlockState().getValue(EngineBlock.HORIZONTAL_FACING));
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    /** Comparator: how full the engine is (Stirling: 15 while it runs). */
    public int analog() {
        if (kind == EngineKind.STIRLING)
            return isRunning() ? 15 : 0;
        if (kind.itemFuel())
            return fuelSlot.getStackInSlot(0).getCount() * 15 / EngineKind.SLOT_LIMIT + (burnTime > 0 && fuelSlot.getStackInSlot(0).isEmpty() ? 1 : 0);
        return tank.getFluidAmount() * 15 / Math.max(1, tank.getCapacity());
    }

    /** Remaining burn time in seconds at full throttle: the current unit plus the queue. */
    public float remainingSeconds() {
        long ticks = Math.max(burnTime, 0);
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty())
            ticks += (long) stack.getCount() * (PyroFuels.burnTime(stack) / EngineKind.ITEM_DIVISOR);
        if (!tank.isEmpty())
            ticks += (long) tank.getFluidAmount() * ticksPerMb(tank.getFluid());
        return ticks / 20f / fuelFactor();
    }

    private int ticksPerMb(FluidStack fluid) {
        if (isGas(fluid) && kind != EngineKind.ROTARY)
            return GasTurbineBlockEntity.ticksPerMb(fluid);
        CombustionFluidFuel.Fuel fuel = CombustionFluidFuel.fuelFor(fluid);
        if (fuel == null)
            return 0;
        return Math.max(1, fuel.burnPerMb() / EngineKind.FLUID_DIVISOR / (kind == EngineKind.ROTARY ? EngineKind.ROTARY_THIRST : 1));
    }

    // ---- Heat -----------------------------------------------------------------------------------------------------

    @Override
    public HeatCondition heatDemand() {
        return kind == EngineKind.STIRLING && !powered ? HeatCondition.HEATED : HeatCondition.NONE;
    }

    /** Stirling: 0 for no usable heat; Kindled gives the base RPM, Seething twice that. A lit open fire counts as Kindled. */
    private int readHeat() {
        BlockState below = level.getBlockState(worldPosition.below());
        if (below.getBlock() instanceof OpenFireBlock && below.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT))
            return kind.rpm();
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(below);
        return heat == HeatLevel.SEETHING ? kind.rpm() * EngineKind.SEETHING_FACTOR : heat == HeatLevel.KINDLED ? kind.rpm() : 0;
    }

    /** The most closed Throttle Valve among the six neighbours (1 with none). */
    private float readThrottle() {
        float fraction = 1f;
        for (Direction dir : Direction.values()) {
            BlockPos at = worldPosition.relative(dir);
            BlockState state = level.getBlockState(at);
            if (state.getBlock() instanceof ThrottleValveBlock)
                fraction = Math.min(fraction, ThrottleValveBlock.fractionAt(level, at, state));
        }
        return fraction;
    }

    // ---- Ticking ----------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        boolean changed = nowPowered != powered;
        powered = nowPowered;

        if (time % 10 == 0) {
            float t = readThrottle();
            if (t != throttle) {
                throttle = t;
                changed = true;
            }
            if (kind.burnsFuel() && readUpgrades())
                changed = true;
        }

        if (kind == EngineKind.STIRLING) {
            if (time % 20 == 0) {
                int heat = readHeat();
                if (heat != heatRpm) {
                    heatRpm = heat;
                    changed = true;
                }
            }
        } else if (!powered) {
            if (burnTime > 0) {
                burnCarry += throttle * fuelFactor();
                int step = (int) burnCarry;
                if (step > 0) {
                    burnCarry -= step;
                    int spent = MachineBuffs.burnScale(this, step); // Maintenance Fuel Economy
                    burnTime -= spent;
                    if (kind.itemFuel())
                        ashTicks += spent * EngineKind.ITEM_DIVISOR;
                }
                if (burnTime <= 0) {
                    burnTime = 0;
                    unitRpm = 0;
                    changed = true;
                }
            }
            if (burnTime <= 0 && startUnit())
                changed = true;
        }

        boolean running = isRunning();
        BlockState state = getBlockState();
        if (state.getBlock() instanceof EngineBlock) {
            BlockState want = state.setValue(EngineBlock.LIT, running);
            if (kind == EngineKind.COGENERATION)
                want = want.setValue(BlazeBurnerBlock.HEAT_LEVEL, running ? HeatLevel.KINDLED : HeatLevel.NONE);
            if (want != state)
                level.setBlock(worldPosition, want, Block.UPDATE_ALL);
        }

        if (changed) {
            updateGeneratedRotation();
            dirty = true;
        }
        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** Starts the next fuel unit. Returns whether one started. */
    private boolean startUnit() {
        switch (kind) {
            case TWO_STROKE -> {
                ItemStack stack = fuelSlot.getStackInSlot(0);
                if (stack.isEmpty() || !isFuelItem(stack))
                    return false;
                lastFuel = stack.copyWithCount(1);
                begin(Math.max(1, PyroFuels.burnTime(stack) / EngineKind.ITEM_DIVISOR), kind.rpm());
                fuelSlot.extractItem(0, 1, false);
                return true;
            }
            case GAS, ROTARY, COGENERATION -> {
                if (tank.isEmpty() || !isFuelFluid(kind, tank.getFluid()))
                    return false;
                FluidStack fluid = tank.getFluid();
                int mb = Math.min(EngineKind.FLUID_UNIT, fluid.getAmount());
                int rpm = kind.rpm();
                if (kind == EngineKind.ROTARY) {
                    CombustionFluidFuel.Fuel fuel = CombustionFluidFuel.fuelFor(fluid);
                    if (fuel != null && fuel.blaze())
                        rpm *= BLAZE_FACTOR;
                }
                int ticks = Math.max(1, mb * ticksPerMb(fluid));
                tank.drain(mb, IFluidHandler.FluidAction.EXECUTE);
                begin(ticks, rpm);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void begin(int ticks, int rpm) {
        burnTime = ticks;
        unitRpm = rpm;
        dirty = true;
        setChanged();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuelSlot);
    }

    // ---- Ash ----------------------------------------------------------------------------------------------------------

    @Override
    public int takeBurnedTicks() {
        int ticks = ashTicks;
        ashTicks = 0;
        return ticks;
    }

    @Override
    public float ashRate() {
        return lastFuel.isEmpty() ? PyroFuels.DEFAULT_ASH : PyroFuels.ashRate(lastFuel);
    }

    @Override
    public float sootRate() {
        return lastFuel.isEmpty() ? PyroFuels.DEFAULT_SOOT : PyroFuels.sootRate(lastFuel);
    }

    // ---- Saving -------------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Fuel", fuelSlot.serializeNBT(registries));
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnTime", burnTime);
        compound.putInt("UnitRpm", unitRpm);
        compound.putBoolean("Powered", powered);
        compound.putFloat("Throttle", throttle);
        compound.putInt("HeatRpm", heatRpm);
        compound.putBoolean("Turbo", turbo);
        compound.putBoolean("Nitro", nitro);
        if (!clientPacket) {
            compound.putFloat("BurnCarry", burnCarry);
            compound.putInt("AshTicks", ashTicks);
            if (!lastFuel.isEmpty())
                compound.put("LastFuel", lastFuel.save(registries));
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        fuelSlot.deserializeNBT(registries, compound.getCompound("Fuel"));
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        burnTime = compound.getInt("BurnTime");
        unitRpm = compound.getInt("UnitRpm");
        powered = compound.getBoolean("Powered");
        throttle = compound.contains("Throttle") ? compound.getFloat("Throttle") : 1f;
        heatRpm = compound.getInt("HeatRpm");
        turbo = compound.getBoolean("Turbo");
        nitro = compound.getBoolean("Nitro");
        if (!clientPacket) {
            burnCarry = compound.getFloat("BurnCarry");
            ashTicks = compound.getInt("AshTicks");
            lastFuel = compound.contains("LastFuel") ? ItemStack.parseOptional(registries, compound.getCompound("LastFuel")) : ItemStack.EMPTY;
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String key = "createevenmorerecipes.pyro.engine.";
        if (powered)
            line(tooltip, Component.translatable(key + "powered"), ChatFormatting.RED);
        else if (isRunning())
            line(tooltip, Component.translatable(key + "running"), ChatFormatting.GREEN);
        else
            line(tooltip, Component.translatable(key + (kind == EngineKind.STIRLING ? "no_heat" : "idle")), ChatFormatting.GRAY);
        if (throttle < 1f)
            line(tooltip, Component.translatable(key + "throttled", Math.round(throttle * 100)), ChatFormatting.YELLOW);
        if (turbo)
            line(tooltip, Component.translatable(key + "turbo"), ChatFormatting.AQUA);
        if (nitro)
            line(tooltip, Component.translatable(key + "nitro"), ChatFormatting.AQUA);
        if (kind.burnsFuel() && remainingSeconds() > 0)
            line(tooltip, Component.translatable(key + "fuel_left", Math.round(remainingSeconds())), ChatFormatting.GOLD);
        if (kind.itemFuel() && !fuelSlot.getStackInSlot(0).isEmpty())
            line(tooltip, fuelSlot.getStackInSlot(0).getHoverName().copy().append(" x" + fuelSlot.getStackInSlot(0).getCount()), ChatFormatting.AQUA);
        if (kind.hasTank())
            containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private static void line(List<Component> tooltip, Component text, ChatFormatting colour) {
        tooltip.add(Component.literal("    ").append(text.copy().withStyle(colour)));
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------------
}
