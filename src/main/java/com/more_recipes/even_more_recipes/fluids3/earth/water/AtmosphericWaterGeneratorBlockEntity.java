package com.more_recipes.even_more_recipes.fluids3.earth.water;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthTank;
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
 * The Atmospheric Water Generator: at {@value #MIN_RPM} RPM or more it makes {@value #BASE} mB x |RPM| / {@value #RPM_DIV} x
 * humidity x cold boost of Atmospheric Water every {@value #INTERVAL} ticks into a {@value #CAPACITY} mB drain-only tank.
 * Humidity is the biome's downfall (at least {@value #MIN_HUMIDITY}) times {@value #RAIN_FACTOR} while it rains on the machine.
 * A Cold Plate beside it boosts it (Chilled 1.5x, Frozen 2.5x, Cryogenic 3x) and spends its fluid while the machine runs.
 */
public class AtmosphericWaterGeneratorBlockEntity extends KineticBlockEntity implements ColdDemander, CompressedMachine {

    public static final String KEY = "createevenmorerecipes.fluids3.water.";
    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final float MIN_RPM = 16f;
    public static final double BASE = 10;
    public static final double RPM_DIV = 32;
    public static final float MIN_HUMIDITY = 0.25f;
    public static final float RAIN_FACTOR = 1.5f;
    public static final double STRESS_IMPACT = 8;

    public enum Status { IDLE, WORKING, SLOW, FULL }

    /** 1, or {@link Tiered#FACTOR} for the Compressed twin: tanks and output. */
    private final int scale = Tiered.scale(getBlockState());
    /** Tank multiplier: 1, 8 or 32 (Supercompressed). */
    private final int tanks = Tiered.tanks(getBlockState());
    private final FluidTank tank = new FluidTank(CAPACITY * tanks, stack -> stack.getFluid() == Fluids3.ATMOSPHERIC_WATER.source().get()) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new EarthTank(tank);
    private boolean tankDirty;
    private int cooldown;
    private double pending;

    private Status status = Status.IDLE;
    private float humidity = 1f;
    private ColdLevel cold = ColdLevel.NONE;
    private float rate;

    public AtmosphericWaterGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    /** Output multiplier of a Cold Plate level. */
    public static float coldBoost(ColdLevel level) {
        return switch (level) {
            case CHILLED -> 1.5f;
            case FROZEN -> 2.5f;
            case CRYOGENIC, ABSOLUTE -> 3f;
            default -> 1f;
        };
    }

    /** A Cold Plate beside it only spends fluid while the generator runs and has room. */
    @Override
    public ColdLevel coldDemand() {
        return Math.abs(getSpeed()) >= MIN_RPM && tank.getSpace() > 0 ? ColdLevel.CHILLED : ColdLevel.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (tankDirty && server.getGameTime() % 10 == 0) {
            tankDirty = false;
            sendData();
        }
        if (++cooldown < INTERVAL)
            return;
        cooldown = 0;
        produce(server);
    }

    private void produce(ServerLevel server) {
        float rpm = Math.abs(getSpeed());
        Status nextStatus;
        float nextHumidity = humidity;
        ColdLevel nextCold = cold;
        float nextRate = 0;
        if (rpm < MIN_RPM) {
            nextStatus = rpm == 0 ? Status.IDLE : Status.SLOW;
            pending = 0;
        } else {
            float downfall = server.getBiome(worldPosition).value().getModifiedClimateSettings().downfall();
            nextHumidity = Math.max(MIN_HUMIDITY, downfall);
            if (server.isRainingAt(worldPosition.above()))
                nextHumidity *= RAIN_FACTOR;
            nextCold = ColdLevel.around(server, worldPosition);
            if (tank.getSpace() <= 0) {
                nextStatus = Status.FULL;
                pending = 0;
            } else {
                nextStatus = Status.WORKING;
                nextRate = (float) (BASE * scale * rpm / RPM_DIV * nextHumidity * coldBoost(nextCold));
                pending += nextRate;
                int want = (int) Math.min(pending, tank.getSpace());
                pending -= want;
                if (want > 0)
                    tank.fill(new FluidStack(Fluids3.ATMOSPHERIC_WATER.source().get(), want), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (nextStatus != status || nextHumidity != humidity || nextCold != cold || Math.abs(nextRate - rate) > 0.05f) {
            status = nextStatus;
            humidity = nextHumidity;
            cold = nextCold;
            rate = nextRate;
            setChanged();
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        if (getSpeed() != 0 && Math.abs(getSpeed()) < MIN_RPM)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "awg.slow", (int) MIN_RPM).withStyle(ChatFormatting.RED)));
        else if (status == Status.FULL)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "awg.full").withStyle(ChatFormatting.RED)));
        else if (status == Status.WORKING)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "awg.rate",
                String.format(Locale.ROOT, "%.1f", rate)).withStyle(ChatFormatting.AQUA)));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "awg.humidity",
            Math.round(humidity * 100)).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "awg.cold." + cold.key()).withStyle(
            cold == ColdLevel.NONE ? ChatFormatting.GRAY : ChatFormatting.AQUA)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Cooldown", cooldown);
        compound.putDouble("Pending", pending);
        compound.putInt("Status", status.ordinal());
        compound.putFloat("Humidity", humidity);
        compound.putInt("Cold", cold.ordinal());
        compound.putFloat("Rate", rate);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        cooldown = compound.getInt("Cooldown");
        pending = compound.getDouble("Pending");
        status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
        humidity = compound.contains("Humidity") ? compound.getFloat("Humidity") : 1f;
        cold = ColdLevel.byOrdinal(compound.getInt("Cold"));
        rate = compound.getFloat("Rate");
        super.read(compound, registries, clientPacket);
    }
}
