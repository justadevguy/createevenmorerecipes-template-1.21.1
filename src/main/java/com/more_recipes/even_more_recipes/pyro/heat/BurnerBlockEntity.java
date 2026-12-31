package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.pyro.AshSource;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.PyroFuels;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.pyro.heat.HeatWork.Need;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.FluidTags;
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
 * The block entity of every Pyro burner (kind from the block, see {@link BurnerKind}). Like the Coke Firebox: the block is KINDLED
 * whenever it has fuel (so a recipe waiting for Heated can start), and fuel is only burnt while the work above wants it
 * ({@link HeatWork#find}, looked up every {@value #CHECK_INTERVAL} ticks): 1 Kindled tick per tick for Heated or a boiler, and the
 * Oil Burner goes SEETHING for a Superheated recipe at {@link BurnerKind#SEETHING_RATE} per tick. Pellet and Gas Burners wait on a
 * Superheated recipe and burn nothing. Redstone puts any burner out.
 */
public class BurnerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, AshSource, BuffHeater, HeatReadout {

    public static final int CHECK_INTERVAL = 10;
    private static final int SYNC_INTERVAL = 20;

    // Assigned in the constructor from the block.
    private final BurnerKind kind;
    private final ItemStackHandler fuelSlot;
    private final FluidTank tank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    /** Kindled ticks left of the unit being burnt. */
    private int fuel;
    /** Pellet: how many times its furnace time the unit burns for (ash is counted per real burn tick). */
    private int unitFactor = 1;
    private Need need = Need.IDLE;
    private boolean powered;
    private int checkCooldown;
    private int syncCooldown;
    /** Burn ticks spent since the Ash Pan last asked (Kindled ticks; divided by the unit factor when taken). */
    private int ashTicks;
    private ItemStack lastFuel = ItemStack.EMPTY;
    private boolean dirty;
    /** Compressed: 4x the tank, and every fuel unit lasts half as long again. */
    private final boolean compressed;

    public BurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        kind = state.getBlock() instanceof BurnerBlock burner ? burner.kind() : BurnerKind.PELLET;
        compressed = state.getBlock() instanceof BurnerBlock burner && burner.compressed();
        fuelSlot = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return BurnerKind.SLOT_LIMIT;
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
        tank = new FluidTank(Math.max(1, kind.tankSize() * (compressed ? 4 : 1)), stack -> isFuelFluid(kind, stack)) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new InsertOnlyItemHandler(fuelSlot);
        fluidHandler = OneTankFluidHandler.fillOnly(tank);
    }

    // ---- Fuels --------------------------------------------------------------------------------------------------------

    /** An item the Pellet Burner burns: it has a burn time and leaves no container (not a lava bucket). */
    public static boolean isFuelItem(ItemStack stack) {
        return !stack.isEmpty() && !stack.hasCraftingRemainingItem() && PyroFuels.burnTime(stack) > 0;
    }

    public static boolean isFuelFluid(BurnerKind kind, FluidStack stack) {
        if (stack.isEmpty())
            return false;
        return switch (kind) {
            case GAS -> GasTurbineBlockEntity.isFuelGas(stack);
            // Lava stays with the Lava Heater: it never becomes a way to Seething heat.
            case OIL -> !stack.getFluid().is(FluidTags.LAVA) && CombustionFluidFuel.fuelFor(stack) != null;
            default -> false;
        };
    }

    /** Kindled ticks one mB of the fluid gives in this burner (0 if it is not its fuel). */
    public static int ticksPerMb(BurnerKind kind, FluidStack stack) {
        if (!isFuelFluid(kind, stack))
            return 0;
        if (kind == BurnerKind.GAS)
            return GasTurbineBlockEntity.ticksPerMb(stack) * BurnerKind.GAS_FACTOR;
        CombustionFluidFuel.Fuel f = CombustionFluidFuel.fuelFor(stack);
        return f == null ? 0 : Math.max(1, f.burnPerMb() / BurnerKind.OIL_DIVISOR);
    }

    /** Kindled ticks one item gives in the Pellet Burner. */
    public static int itemTicks(ItemStack stack) {
        return PyroFuels.burnTime(stack) * factorOf(stack);
    }

    private static int factorOf(ItemStack stack) {
        return stack.is(Pyro.FUEL_PELLET.get()) ? BurnerKind.PELLET_FACTOR : 1;
    }

    public BurnerKind kind() { return kind; }
    public ItemStackHandler fuelSlot() { return fuelSlot; }
    public FluidTank tank() { return tank; }
    public IItemHandler itemHandler() { return kind.itemFuel() ? itemHandler : null; }
    public IFluidHandler fluidHandler() { return kind.hasTank() ? fluidHandler : null; }

    private boolean hasFuel() {
        if (fuel > 0)
            return true;
        return kind.itemFuel() ? !fuelSlot.getStackInSlot(0).isEmpty() : tank.getFluidAmount() > 0;
    }

    private int stretch(int ticks) {
        return compressed ? ticks * 3 / 2 : ticks;
    }

    /** Kindled ticks of fuel held: the unit plus the slot or tank. */
    public long storedTicks() {
        long ticks = fuel;
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty())
            ticks += (long) stack.getCount() * stretch(itemTicks(stack));
        if (!tank.isEmpty())
            ticks += (long) tank.getFluidAmount() * stretch(ticksPerMb(kind, tank.getFluid()));
        return ticks;
    }

    /** Comparator: how full the slot or tank is. */
    public int analog() {
        if (kind.itemFuel()) {
            int count = fuelSlot.getStackInSlot(0).getCount();
            return count == 0 ? (fuel > 0 ? 1 : 0) : Math.max(1, count * 15 / BurnerKind.SLOT_LIMIT);
        }
        int amount = tank.getFluidAmount();
        return amount == 0 ? (fuel > 0 ? 1 : 0) : Math.max(1, amount * 15 / tank.getCapacity());
    }

    // ---- Ticking --------------------------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Kindled ticks spent per tick for this heat and work. */
    private static int rate(HeatLevel heat, Need need) {
        if (heat == HeatLevel.SEETHING)
            return BurnerKind.SEETHING_RATE;
        return heat == HeatLevel.KINDLED && (need == Need.HEATED || need == Need.BOILER) ? 1 : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        boolean changed = nowPowered != powered;
        powered = nowPowered;

        boolean has = hasFuel();
        Need newNeed = need;
        if (!has || powered) {
            newNeed = Need.IDLE;
            checkCooldown = 0;
        } else if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            newNeed = HeatWork.find(level, worldPosition);
        }
        if (newNeed != need) {
            need = newNeed;
            changed = true;
        }

        HeatLevel heat = !has || powered ? HeatLevel.NONE
            : need == Need.SUPERHEATED && kind.canSeethe() ? HeatLevel.SEETHING : HeatLevel.KINDLED;
        setHeat(heat);

        int rate = rate(heat, need);
        if (rate > 0) {
            if (fuel <= 0 && startUnit())
                changed = true;
            if (fuel > 0) {
                int spent = MachineBuffs.burnScale(this, rate); // Maintenance Fuel Economy
                fuel = Math.max(0, fuel - spent);
                if (kind != BurnerKind.GAS)
                    ashTicks += spent;
                if (fuel == 0)
                    setChanged(); // the comparator tells the last unit from an empty burner
                else
                    level.blockEntityChanged(worldPosition); // save only, no comparator update every tick
            }
            if (syncCooldown-- <= 0) {
                syncCooldown = SYNC_INTERVAL - 1;
                dirty = true;
            }
        } else
            syncCooldown = 0;

        if (changed || dirty) {
            dirty = false;
            sendData();
        }
    }

    /** Takes the next unit of fuel. Returns whether one started. */
    private boolean startUnit() {
        if (kind.itemFuel()) {
            ItemStack stack = fuelSlot.getStackInSlot(0);
            if (!isFuelItem(stack))
                return false;
            lastFuel = stack.copyWithCount(1);
            unitFactor = factorOf(stack);
            fuel = Math.max(1, stretch(itemTicks(stack)));
            fuelSlot.extractItem(0, 1, false);
            return true;
        }
        FluidStack fluid = tank.getFluid();
        int perMb = ticksPerMb(kind, fluid);
        if (perMb <= 0)
            return false;
        int mb = Math.min(BurnerKind.FLUID_UNIT, fluid.getAmount());
        tank.drain(mb, IFluidHandler.FluidAction.EXECUTE);
        unitFactor = 1;
        fuel = stretch(mb * perMb);
        return true;
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof BurnerBlock) || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), Block.UPDATE_ALL);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuelSlot);
    }

    // ---- Ash -------------------------------------------------------------------------------------------------------------

    @Override
    public int takeBurnedTicks() {
        int factor = Math.max(1, unitFactor);
        int ticks = ashTicks / factor;
        ashTicks -= ticks * factor;
        return ticks;
    }

    @Override
    public float ashRate() {
        if (kind == BurnerKind.OIL)
            return 0f;
        return lastFuel.isEmpty() ? PyroFuels.DEFAULT_ASH : PyroFuels.ashRate(lastFuel);
    }

    @Override
    public float sootRate() {
        if (kind == BurnerKind.OIL)
            return BurnerKind.OIL_SOOT;
        return lastFuel.isEmpty() ? PyroFuels.DEFAULT_SOOT : PyroFuels.sootRate(lastFuel);
    }

    // ---- Saving -----------------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Fuel", fuelSlot.serializeNBT(registries));
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("FuelTicks", fuel);
        compound.putInt("UnitFactor", unitFactor);
        compound.putBoolean("Powered", powered);
        compound.putInt("Need", need.ordinal());
        if (!clientPacket) {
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
        fuel = compound.getInt("FuelTicks");
        unitFactor = Math.max(1, compound.getInt("UnitFactor"));
        powered = compound.getBoolean("Powered");
        need = Need.values()[Math.min(compound.getInt("Need"), Need.values().length - 1)];
        if (!clientPacket) {
            ashTicks = compound.getInt("AshTicks");
            lastFuel = compound.contains("LastFuel") ? ItemStack.parseOptional(registries, compound.getCompound("LastFuel")) : ItemStack.EMPTY;
        }
    }

    // ---- Goggles and Display ----------------------------------------------------------------------------------------------

    private String workKey() {
        if (powered)
            return "powered";
        if (!hasFuel())
            return "no_fuel";
        return switch (need) {
            case HEATED -> "heated";
            case SUPERHEATED -> kind.canSeethe() ? "superheated" : "needs_oil";
            case BOILER -> "boiler";
            case BLOCKED -> "blocked";
            default -> "idle";
        };
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, kind.id());
        HeatLevel heat = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL);
        PyroGoggles.value(tooltip, "heat", Component.translatable("createevenmorerecipes.pyro.heat." + HeatWork.key(heat)),
            heat == HeatLevel.SEETHING ? ChatFormatting.AQUA : heat == HeatLevel.KINDLED ? ChatFormatting.GOLD : ChatFormatting.RED);
        String work = workKey();
        PyroGoggles.value(tooltip, "work." + work, "", work.equals("heated") || work.equals("superheated") || work.equals("boiler")
            ? ChatFormatting.GREEN : work.equals("idle") ? ChatFormatting.DARK_GRAY : ChatFormatting.YELLOW);
        long stored = storedTicks();
        if (stored > 0) {
            int rate = Math.max(1, rate(heat, need));
            PyroGoggles.value(tooltip, "burn_left", PyroGoggles.seconds((int) Math.min(Integer.MAX_VALUE, stored / rate)), ChatFormatting.GOLD);
        }
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (kind.itemFuel() && !stack.isEmpty())
            tooltip.add(Component.literal("     ").append(stack.getHoverName().copy().append(" x" + stack.getCount()))
                .withStyle(ChatFormatting.AQUA));
        if (kind.hasTank())
            containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    @Override
    public List<MutableComponent> heatReadout() {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.goggles.pyro.burn_left", PyroGoggles.seconds((int) Math.min(Integer.MAX_VALUE,
            storedTicks() / Math.max(1, rate(getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL), need))))));
        return lines;
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------------------
}
