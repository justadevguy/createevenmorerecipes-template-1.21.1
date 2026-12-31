package com.more_recipes.even_more_recipes.lubrication.central;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.kinetic.lubricator.LubricatedNetwork;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Central Lubricator: an 8000 mB lubricant tank and a 16000 mB Spent Oil tank on a shaft. Every {@value #PASS_TICKS}
 * ticks while turning it walks its kinetic network and tops up (see {@link Lubrications#topUpCost}) up to
 * {@value #MAX_MACHINES} machines within {@value #RANGE} blocks, returning {@link Lubrications#SPENT_OIL_FRACTION} of the
 * oil as Spent Oil; with a full Spent Oil tank it does nothing. On Gear Oil or Synthetic Lubricant it also does the
 * Lubricator's job: {@value #OIL_PER_USE} mB per {@value #NETWORK_INTERVAL} ticks keeps the network's stress at 75%.
 */
public class CentralLubricatorBlockEntity extends KineticBlockEntity {

    public static final int LUBRICANT_CAPACITY = 8000;
    public static final int SPENT_CAPACITY = 16000;
    public static final int PASS_TICKS = 40;
    public static final int RANGE = 16;
    public static final int MAX_MACHINES = 64;
    public static final int NETWORK_INTERVAL = 10;
    public static final int OIL_PER_USE = 1;
    public static final int HOLD_TICKS = 20;
    /** The oiled blockstate lasts this long after the last work. */
    private static final int OILED_TICKS = 40;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final FluidTank lubricantTank;
    private final FluidTank spentTank;
    private final IFluidHandler fluidHandler;

    /** Fractional Spent Oil not yet returned. */
    private float spentCarry;
    private int machinesOiled;
    private boolean networkActive;
    private long lastWork = Long.MIN_VALUE / 2;
    private long expiryCheck;
    private boolean dirty;

    public CentralLubricatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        lubricantTank = new FluidTank(LUBRICANT_CAPACITY, Lubricant::isLubricant) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        spentTank = new FluidTank(SPENT_CAPACITY, stack -> stack.getFluid() == LubricationFluids.SPENT_OIL.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fluidHandler = new TwoTanks();
    }

    public FluidTank lubricantTank() {
        return lubricantTank;
    }

    public FluidTank spentTank() {
        return spentTank;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public int machinesOiled() {
        return machinesOiled;
    }

    public boolean networkActive() {
        return networkActive;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % NETWORK_INTERVAL == 0)
            networkJob(now);
        if (Math.floorMod(now + worldPosition.hashCode(), PASS_TICKS) == 0)
            machinePass(now);
        if (expiryCheck != 0 && now >= expiryCheck) {
            expiryCheck = 0;
            if (hasNetwork() && !LubricatedNetwork.of(getOrCreateNetwork()).createevenmorerecipes$isLubricated(now))
                getOrCreateNetwork().updateStress();
        }
        if (now % 10 == 0) {
            updateOiled(now);
            if (dirty) {
                dirty = false;
                sendData();
            }
        }
    }

    private Lubricant lubricant() {
        return Lubricant.forFluid(lubricantTank.getFluid());
    }

    /** The Lubricator's job, on Gear Oil and Synthetic Lubricant. */
    private void networkJob(long now) {
        Lubricant lubricant = lubricant();
        boolean stressOil = lubricant == Lubricant.GEAR_OIL || lubricant == Lubricant.SYNTHETIC_LUBRICANT
            || lubricant == Lubricant.PERFLUORO_OIL;
        boolean turning = hasNetwork() && getTheoreticalSpeed() != 0;
        if (stressOil && turning && lubricantTank.getFluidAmount() >= OIL_PER_USE) {
            lubricantTank.drain(OIL_PER_USE, IFluidHandler.FluidAction.EXECUTE);
            KineticNetwork network = getOrCreateNetwork();
            LubricatedNetwork lubricated = LubricatedNetwork.of(network);
            boolean was = lubricated.createevenmorerecipes$isLubricated(now);
            lubricated.createevenmorerecipes$setLubricatedUntil(now + HOLD_TICKS);
            if (!was)
                network.updateStress();
            expiryCheck = 0;
            lastWork = now;
            setNetworkActive(true);
        } else if (networkActive) {
            setNetworkActive(false);
            if (hasNetwork())
                expiryCheck = LubricatedNetwork.of(getOrCreateNetwork()).createevenmorerecipes$getLubricatedUntil() + 1;
        }
    }

    /** Tops up the machines of the network within range. */
    private void machinePass(long now) {
        Lubricant lubricant = lubricant();
        if (lubricant == null || getSpeed() == 0 || !hasNetwork() || network == null)
            return;
        if (spentTank.getFluidAmount() >= spentTank.getCapacity()) {
            setMachinesOiled(0);
            return;
        }
        KineticNetwork kineticNetwork = getOrCreateNetwork();
        if (kineticNetwork == null)
            return;
        Set<BlockEntity> seen = new HashSet<>();
        int checked = 0;
        int oiled = 0;
        for (KineticBlockEntity member : kineticNetwork.members.keySet()) {
            if (checked >= MAX_MACHINES)
                break;
            if (member == null || member.isRemoved() || member.getBlockPos().distSqr(worldPosition) > RANGE * RANGE)
                continue;
            BlockEntity machine = Lubrications.resolve(member);
            if (machine == null || !Lubrications.isMachine(machine) || !seen.add(machine))
                continue;
            checked++;
            int cost = Lubrications.topUpCost(machine, lubricant);
            if (cost <= 0 || lubricantTank.getFluidAmount() < cost)
                continue;
            float spent = cost * Lubrications.SPENT_OIL_FRACTION;
            if (spentTank.getCapacity() - spentTank.getFluidAmount() < Math.ceil(spentCarry + spent))
                break;
            if (!Lubrications.apply(machine, lubricant, Lubrications.GRANT_TICKS))
                continue;
            lubricantTank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            spentCarry += spent;
            int whole = (int) spentCarry;
            if (whole > 0) {
                spentCarry -= whole;
                spentTank.fill(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), whole),
                    IFluidHandler.FluidAction.EXECUTE);
            }
            oiled++;
        }
        if (oiled > 0)
            lastWork = now;
        setMachinesOiled(oiled);
    }

    private void setMachinesOiled(int count) {
        if (machinesOiled == count)
            return;
        machinesOiled = count;
        dirty = true;
        setChanged();
    }

    private void setNetworkActive(boolean active) {
        if (networkActive == active)
            return;
        networkActive = active;
        dirty = true;
        setChanged();
    }

    private void updateOiled(long now) {
        boolean oiled = networkActive || now - lastWork <= OILED_TICKS;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof CentralLubricatorBlock && state.getValue(CentralLubricatorBlock.OILED) != oiled)
            level.setBlock(worldPosition, state.setValue(CentralLubricatorBlock.OILED, oiled), Block.UPDATE_ALL);
    }

    @Override
    public void remove() {
        // Taken away while lubricating: the network goes back to full stress now (another Lubricator re-applies it).
        if (level != null && !level.isClientSide && networkActive && hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            LubricatedNetwork.of(network).createevenmorerecipes$setLubricatedUntil(Long.MIN_VALUE);
            network.updateStress();
        }
        super.remove();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", lubricantTank.writeToNBT(registries, new CompoundTag()));
        compound.put("SpentTank", spentTank.writeToNBT(registries, new CompoundTag()));
        compound.putFloat("SpentCarry", spentCarry);
        compound.putInt("MachinesOiled", machinesOiled);
        compound.putBoolean("NetworkActive", networkActive);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        lubricantTank.readFromNBT(registries, compound.getCompound("Tank"));
        spentTank.readFromNBT(registries, compound.getCompound("SpentTank"));
        spentCarry = compound.getFloat("SpentCarry");
        machinesOiled = compound.getInt("MachinesOiled");
        networkActive = compound.getBoolean("NetworkActive");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.central_lubricator.machines", machinesOiled)).withStyle(
                machinesOiled > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        if (networkActive)
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.central_lubricator.network")).withStyle(ChatFormatting.AQUA));
        if (spentTank.getFluidAmount() >= spentTank.getCapacity())
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.central_lubricator.spent_full")).withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Tank 0: lubricants go in (fill only). Tank 1: Spent Oil comes out (drain only). */
    private class TwoTanks implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return t == 0 ? lubricantTank.getFluid() : spentTank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return t == 0 ? lubricantTank.getCapacity() : spentTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t == 0 ? lubricantTank.isFluidValid(stack) : spentTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return lubricantTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return spentTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return spentTank.drain(maxDrain, action);
        }
    }
}
