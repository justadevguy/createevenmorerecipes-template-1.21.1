package com.more_recipes.even_more_recipes.fluids.scrubber;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Flue Gas Scrubber (F4a C5). On lazy ticks (every {@value #LAZY} ticks) it asks {@link ScrubberHosts} whether the
 * host under it (through any Smokestack column) is working and counts those ticks. Every {@value #CYCLE_TICKS} working
 * ticks it adds {@value #CO2_PER_CYCLE} mB Carbon Dioxide to its CO2 tank and {@value #SO2_PER_CYCLE} mB Sulfur Dioxide
 * to its SO2 tank (both {@value #GAS_TANK} mB, drain only). With {@value #LYE_PER_CYCLE} mB Lye per cycle in the Lye tank
 * ({@value #LYE_TANK} mB, fill only) the SO2 is scrubbed instead: every {@value #CYCLES_PER_GYPSUM} scrubbed cycles it
 * makes 1 Gypsum into its 9 slot buffer (with a full buffer the scrub waits and the SO2 goes to the tank). Gas that
 * does not fit a full tank is lost. It never touches the host's draft ({@code SmokestackDraft} counts the column past it).
 */
public class FlueGasScrubberBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int LAZY = 10;
    public static final int CYCLE_TICKS = 100;
    public static final int CO2_PER_CYCLE = 50;
    public static final int SO2_PER_CYCLE = 10;
    public static final int LYE_PER_CYCLE = 10;
    public static final int CYCLES_PER_GYPSUM = 5;
    public static final int GAS_TANK = 4000;
    public static final int LYE_TANK = 1000;
    public static final int BUFFER_SLOTS = 9;

    public final FluidTank co2Tank;
    public final FluidTank so2Tank;
    public final FluidTank lyeTank;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new ScrubberFluids();
    private final IItemHandler itemHandler;
    private final ScrubberHosts.ScrubberCache cache = new ScrubberHosts.ScrubberCache();

    private int workTicks;
    private int scrubbed;
    private boolean working;
    private boolean hostFound;
    private boolean dirty;

    public FlueGasScrubberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        co2Tank = gasTank();
        so2Tank = gasTank();
        lyeTank = new FluidTank(LYE_TANK, s -> s.getFluid() == ExpansionFluids.LYE.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        outputInv = new ItemStackHandler(BUFFER_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new BufferExtract();
        setLazyTickRate(LAZY);
    }

    private FluidTank gasTank() {
        return new FluidTank(GAS_TANK) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public boolean isWorking() {
        return working;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        BlockPos host = ScrubberHosts.hostPos(level, worldPosition);
        boolean now = host != null && ScrubberHosts.working(level, host, cache);
        boolean found = host != null && !level.getBlockState(host).isAir();
        if (now != working || found != hostFound) {
            working = now;
            hostFound = found;
            dirty = true;
            setChanged();
        }
        if (!now)
            return;
        workTicks += LAZY;
        while (workTicks >= CYCLE_TICKS) {
            workTicks -= CYCLE_TICKS;
            cycle();
        }
        setChanged();
    }

    private void cycle() {
        co2Tank.fill(new FluidStack(ExpansionFluids.CARBON_DIOXIDE.source().get(), CO2_PER_CYCLE), IFluidHandler.FluidAction.EXECUTE);
        boolean scrub = lyeTank.getFluidAmount() >= LYE_PER_CYCLE
            && (scrubbed + 1 < CYCLES_PER_GYPSUM || canStoreGypsum());
        if (!scrub) {
            so2Tank.fill(new FluidStack(ExpansionFluids.SULFUR_DIOXIDE.source().get(), SO2_PER_CYCLE), IFluidHandler.FluidAction.EXECUTE);
            return;
        }
        lyeTank.drain(LYE_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        if (++scrubbed >= CYCLES_PER_GYPSUM) {
            ItemHandlerHelper.insertItemStacked(outputInv, new ItemStack(ExpansionItems.GYPSUM.get()), false);
            scrubbed = 0;
        }
    }

    private boolean canStoreGypsum() {
        return ItemHandlerHelper.insertItemStacked(outputInv, new ItemStack(ExpansionItems.GYPSUM.get()), true).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("WorkTicks", workTicks);
        compound.putInt("Scrubbed", scrubbed);
        compound.putBoolean("Working", working);
        compound.putBoolean("HostFound", hostFound);
        compound.put("Co2", co2Tank.writeToNBT(registries, new CompoundTag()));
        compound.put("So2", so2Tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Lye", lyeTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Items", outputInv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        workTicks = compound.getInt("WorkTicks");
        scrubbed = compound.getInt("Scrubbed");
        working = compound.getBoolean("Working");
        hostFound = compound.getBoolean("HostFound");
        co2Tank.readFromNBT(registries, compound.getCompound("Co2"));
        so2Tank.readFromNBT(registries, compound.getCompound("So2"));
        lyeTank.readFromNBT(registries, compound.getCompound("Lye"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component host = Component.translatable(hostFound ? "createevenmorerecipes.scrubber.host_found"
            : "createevenmorerecipes.scrubber.no_host").withStyle(hostFound ? ChatFormatting.GREEN : ChatFormatting.RED);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.scrubber.host", host))
            .withStyle(ChatFormatting.GRAY));
        Component state = Component.translatable(working ? "createevenmorerecipes.scrubber.working" : "createevenmorerecipes.scrubber.idle")
            .withStyle(working ? ChatFormatting.GOLD : ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.scrubber.state", state))
            .withStyle(ChatFormatting.GRAY));
        boolean scrubbing = lyeTank.getFluidAmount() >= LYE_PER_CYCLE;
        tooltip.add(Component.literal("    ").append(Component.translatable(scrubbing ? "createevenmorerecipes.scrubber.scrubbing"
            : "createevenmorerecipes.scrubber.venting")).withStyle(scrubbing ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        int gypsum = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            gypsum += outputInv.getStackInSlot(slot).getCount();
        if (gypsum > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.scrubber.gypsum", gypsum))
                .withStyle(ChatFormatting.YELLOW));
        return true;
    }

    /** Three tanks: [0] CO2, [1] SO2 (drain only), [2] Lye (fill only). */
    private class ScrubberFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? co2Tank.getFluid() : tank == 1 ? so2Tank.getFluid() : lyeTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 2 ? LYE_TANK : GAS_TANK;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 2 && lyeTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return lyeTank.isFluidValid(resource) ? lyeTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidStack drained = co2Tank.drain(resource, action);
            return drained.isEmpty() ? so2Tank.drain(resource, action) : drained;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack drained = co2Tank.drain(maxDrain, action);
            return drained.isEmpty() ? so2Tank.drain(maxDrain, action) : drained;
        }
    }

    /** The Gypsum buffer: take only. */
    private class BufferExtract implements IItemHandler {
        @Override
        public int getSlots() {
            return outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
