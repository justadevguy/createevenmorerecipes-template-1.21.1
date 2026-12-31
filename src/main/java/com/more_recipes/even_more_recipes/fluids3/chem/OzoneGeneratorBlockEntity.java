package com.more_recipes.even_more_recipes.fluids3.chem;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Ozone Generator: at {@value #MIN_RPM} RPM or more it makes {@value #BASE} mB x |RPM| / {@value #RPM_DIV} x cold boost of
 * Ozone every {@value #INTERVAL} ticks, from {@value #OXYGEN_PER_OZONE} mB of Oxygen or {@value #AIR_PER_OZONE} mB of Compressed
 * Air per mB. Feed tank and Ozone tank hold {@value #CAPACITY} mB each; pipes fill the feed tank and drain the Ozone tank. A Cold
 * Plate beside it boosts the output like the Atmospheric Water Generator's (Chilled 1.5x, Frozen 2.5x, Cryogenic 3x).
 */
public class OzoneGeneratorBlockEntity extends KineticBlockEntity implements ColdDemander, CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.chem.ozone.";
    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final float MIN_RPM = 32f;
    public static final double BASE = 5;
    public static final double RPM_DIV = 32;
    public static final int OXYGEN_PER_OZONE = 2;
    public static final int AIR_PER_OZONE = 10;
    public static final double STRESS_IMPACT = 12;

    public enum Status { IDLE, WORKING, SLOW, FULL, NO_FEED }

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks and output. */
    private final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank feed = new FluidTank(CAPACITY * tanks, stack -> feedCost(stack.getFluid()) > 0) {
        @Override
        protected void onContentsChanged() {
            tanksDirty = true;
            setChanged();
        }
    };
    private final FluidTank ozone = new FluidTank(CAPACITY * tanks, stack -> stack.getFluid() == Fluids3.OZONE.source().get()) {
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
    private ColdLevel cold = ColdLevel.NONE;
    private float rate;

    public OzoneGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** mB of this feed gas per mB of Ozone, or 0 if it isn't a feed gas. */
    public static int feedCost(Fluid fluid) {
        if (fluid == ExpansionFluids.OXYGEN.source().get())
            return OXYGEN_PER_OZONE;
        if (fluid == ExpansionFluids.COMPRESSED_AIR.source().get())
            return AIR_PER_OZONE;
        return 0;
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
    public ColdLevel coldDemand() {
        return status == Status.WORKING ? ColdLevel.CHILLED : ColdLevel.NONE;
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
        produce(server);
    }

    private void produce(ServerLevel server) {
        float rpm = Math.abs(getSpeed());
        Status next;
        ColdLevel nextCold = cold;
        float nextRate = 0;
        int cost = feedCost(feed.getFluid().getFluid());
        if (rpm < MIN_RPM) {
            next = rpm == 0 ? Status.IDLE : Status.SLOW;
            pending = 0;
        } else if (cost == 0 || feed.getFluidAmount() < cost) {
            next = Status.NO_FEED;
            pending = 0;
        } else if (ozone.getSpace() <= 0) {
            next = Status.FULL;
            pending = 0;
        } else {
            next = Status.WORKING;
            nextCold = ColdLevel.around(server, worldPosition);
            nextRate = (float) (BASE * scale * rpm / RPM_DIV * AtmosphericWaterGeneratorBlockEntity.coldBoost(nextCold));
            pending += nextRate;
            int want = (int) Math.min(Math.min(pending, ozone.getSpace()), feed.getFluidAmount() / cost);
            pending -= want;
            if (want > 0) {
                feed.drain(want * cost, IFluidHandler.FluidAction.EXECUTE);
                ozone.fill(new FluidStack(Fluids3.OZONE.source().get(), want), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (next != status || nextCold != cold || Math.abs(nextRate - rate) > 0.05f) {
            status = next;
            cold = nextCold;
            rate = nextRate;
            setChanged();
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        Component line = switch (status) {
            case SLOW -> Component.translatable(KEY + "slow", (int) MIN_RPM).withStyle(ChatFormatting.RED);
            case FULL -> Component.translatable(KEY + "full").withStyle(ChatFormatting.RED);
            case NO_FEED -> Component.translatable(KEY + "no_feed").withStyle(ChatFormatting.GOLD);
            case WORKING -> Component.translatable(KEY + "rate", String.format(Locale.ROOT, "%.1f", rate)).withStyle(ChatFormatting.AQUA);
            default -> null;
        };
        if (line != null)
            tooltip.add(Component.literal("    ").append(line));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluids3.water.awg.cold." + cold.key())
            .withStyle(cold == ColdLevel.NONE ? ChatFormatting.GRAY : ChatFormatting.AQUA)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Feed", feed.writeToNBT(registries, new CompoundTag()));
        compound.put("Ozone", ozone.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Cooldown", cooldown);
        compound.putDouble("Pending", pending);
        compound.putInt("Status", status.ordinal());
        compound.putInt("Cold", cold.ordinal());
        compound.putFloat("Rate", rate);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        feed.readFromNBT(registries, compound.getCompound("Feed"));
        ozone.readFromNBT(registries, compound.getCompound("Ozone"));
        cooldown = compound.getInt("Cooldown");
        pending = compound.getDouble("Pending");
        status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
        cold = ColdLevel.byOrdinal(compound.getInt("Cold"));
        rate = compound.getFloat("Rate");
        super.read(compound, registries, clientPacket);
    }

    /** Tank 0 is the feed (fill only), tank 1 the Ozone (drain only). */
    private class Handler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? feed.getFluid() : ozone.getFluid();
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
            return ozone.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return ozone.drain(maxDrain, action);
        }
    }
}
