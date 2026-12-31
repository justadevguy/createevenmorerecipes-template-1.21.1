package com.more_recipes.even_more_recipes.fluids3.power;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Redox Charger: the consuming half of the Redox Flow Battery. At {@value #MIN_RPM} RPM or more it turns
 * {@value #PER_RPM} mB x |RPM| a second of Discharged Electrolyte into Charged Electrolyte (16 SU per RPM, so 64 SU-seconds per mB;
 * the Redox Discharger gives back 44.8, 70%). Both tanks hold {@value #CAPACITY} mB: pipes fill the feed and drain the charged
 * electrolyte, which also fits a Canister.
 */
public class RedoxChargerBlockEntity extends KineticBlockEntity implements CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.power.charger.";
    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final float MIN_RPM = 16f;
    public static final double PER_RPM = 0.25;
    public static final double STRESS_IMPACT = 16;

    public enum Status { IDLE, WORKING, SLOW, FULL, NO_FEED }

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks and output. */
    private final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank feed = new FluidTank(CAPACITY * tanks, stack -> stack.getFluid() == Fluids3.DISCHARGED_ELECTROLYTE.source().get()) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final FluidTank charged = new FluidTank(CAPACITY * tanks, stack -> stack.getFluid() == Fluids3.CHARGED_ELECTROLYTE.source().get()) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new Handler();
    private boolean tanksDirty;
    private int cooldown;
    private double pending;
    private Status status = Status.IDLE;
    private float rate;

    public RedoxChargerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isCompressed() {
        return scale > 1;
    }

    @Override
    public CompressionTier compressionTier() {
        return Tiered.tier(getBlockState());
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (tanksDirty && server.getGameTime() % 10 == 0) {
            tanksDirty = false;
            sendData();
        }
        if (++cooldown < INTERVAL)
            return;
        cooldown = 0;
        work();
    }

    private void work() {
        float rpm = Math.abs(getSpeed());
        Status next;
        float nextRate = 0;
        if (rpm < MIN_RPM) {
            next = rpm == 0 ? Status.IDLE : Status.SLOW;
            pending = 0;
        } else if (feed.isEmpty()) {
            next = Status.NO_FEED;
            pending = 0;
        } else if (charged.getSpace() <= 0) {
            next = Status.FULL;
            pending = 0;
        } else {
            next = Status.WORKING;
            nextRate = (float) (PER_RPM * scale * rpm);
            pending += nextRate;
            int want = (int) Math.min(Math.min(pending, charged.getSpace()), feed.getFluidAmount());
            pending -= want;
            if (want > 0) {
                feed.drain(want, IFluidHandler.FluidAction.EXECUTE);
                charged.fill(new FluidStack(Fluids3.CHARGED_ELECTROLYTE.source().get(), want), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (next != status || Math.abs(nextRate - rate) > 0.05f) {
            status = next;
            rate = nextRate;
            setChanged();
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        compressionTier().addGoggleLine(tooltip);
        Component line = switch (status) {
            case SLOW -> Component.translatable(KEY + "slow", (int) MIN_RPM).withStyle(ChatFormatting.RED);
            case FULL -> Component.translatable(KEY + "full").withStyle(ChatFormatting.RED);
            case NO_FEED -> Component.translatable(KEY + "no_feed").withStyle(ChatFormatting.GOLD);
            case WORKING -> Component.translatable(KEY + "rate", String.format(Locale.ROOT, "%.1f", rate)).withStyle(ChatFormatting.LIGHT_PURPLE);
            default -> null;
        };
        if (line != null)
            tooltip.add(Component.literal("    ").append(line));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Feed", feed.writeToNBT(registries, new CompoundTag()));
        compound.put("Charged", charged.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Cooldown", cooldown);
        compound.putDouble("Pending", pending);
        compound.putInt("Status", status.ordinal());
        compound.putFloat("Rate", rate);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        feed.readFromNBT(registries, compound.getCompound("Feed"));
        charged.readFromNBT(registries, compound.getCompound("Charged"));
        cooldown = compound.getInt("Cooldown");
        pending = compound.getDouble("Pending");
        status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
        rate = compound.getFloat("Rate");
        super.read(compound, registries, clientPacket);
    }

    /** Tank 0 is the feed (fill only), tank 1 the Charged Electrolyte (drain only). */
    private class Handler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? feed.getFluid() : charged.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY * tanks;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && feed.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return feed.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return charged.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return charged.drain(maxDrain, action);
        }
    }
}
