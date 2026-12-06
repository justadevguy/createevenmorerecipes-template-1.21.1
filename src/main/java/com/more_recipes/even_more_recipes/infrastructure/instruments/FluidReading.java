package com.more_recipes.even_more_recipes.infrastructure.instruments;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * What a Pressure Gauge sees on its host: the total fill of every tank of the host's fluid handler (sum of amounts over
 * sum of capacities), or, on a Create fluid pipe, the pipe pressure against {@link #PIPE_FULL_SCALE}. A record so the
 * block entity can compare and sync it. {@code boilerEngines} is -1 unless the host is part of an active Create boiler.
 */
public record FluidReading(Fluid fluid, long amount, long capacity, boolean pipe, int boilerHeat, int boilerEngines) {

    /** Pipe pressure (the RPM a pump puts on it) that fills the needle: a Steel pump at 256 RPM (4 x 256). */
    public static final int PIPE_FULL_SCALE = 1024;

    /** The reading of the host block at {@code host}, seen from its {@code face}; null if it has neither handler nor pipe. */
    @Nullable
    public static FluidReading read(Level level, BlockPos host, Direction face) {
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, host, face);
        if (handler != null) {
            long amount = 0, capacity = 0;
            Fluid fluid = Fluids.EMPTY;
            for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack stack = handler.getFluidInTank(i);
                amount += stack.getAmount();
                capacity += handler.getTankCapacity(i);
                if (fluid == Fluids.EMPTY && !stack.isEmpty())
                    fluid = stack.getFluid();
            }
            int heat = 0, engines = -1;
            if (level.getBlockEntity(host) instanceof FluidTankBlockEntity tank) {
                FluidTankBlockEntity controller = tank.getControllerBE();
                if (controller != null && controller.boiler.isActive()) {
                    heat = controller.boiler.activeHeat;
                    engines = controller.boiler.attachedEngines;
                }
            }
            return new FluidReading(fluid, amount, capacity, false, heat, engines);
        }
        FluidTransportBehaviour pipe = FluidPropagator.getPipe(level, host);
        if (pipe == null || pipe.interfaces == null)
            return null;
        float pressure = 0;
        Fluid fluid = Fluids.EMPTY;
        for (PipeConnection connection : pipe.interfaces.values()) {
            pressure = Math.max(pressure, Math.max(connection.getPressure().getFirst(), connection.getPressure().getSecond()));
            FluidStack flowing = connection.provideOutboundFlow();
            if (flowing.isEmpty())
                flowing = connection.getProvidedFluid();
            if (fluid == Fluids.EMPTY && !flowing.isEmpty())
                fluid = flowing.getFluid();
        }
        return new FluidReading(fluid, Math.round(pressure), PIPE_FULL_SCALE, true, 0, -1);
    }

    /** True if the host could be read at all (a handler or a pipe). */
    public static boolean hasHost(Level level, BlockPos host, Direction face) {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, host, face) != null
            || FluidPropagator.getPipe(level, host) != null;
    }

    public static final FluidReading NONE = new FluidReading(Fluids.EMPTY, 0, 0, false, 0, -1);

    /** Fill from 0 to 1. */
    public double fraction() {
        return capacity <= 0 ? 0 : Math.min(1.0, (double) amount / capacity);
    }

    /** Needle position 0..8. */
    public int needle() {
        return (int) Math.floor(fraction() * 8 + 0.5);
    }

    /** Comparator signal: fill x 15, rounded down. */
    public int signal() {
        return capacity <= 0 ? 0 : (int) Math.min(15, amount * 15 / capacity);
    }

    public int percent() {
        return (int) Math.round(fraction() * 100);
    }

    public boolean hasFluid() {
        return fluid != Fluids.EMPTY;
    }

    public Component fluidName() {
        return hasFluid() ? new FluidStack(fluid, 1).getHoverName() : Component.translatable("createevenmorerecipes.instruments.empty");
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        tag.putLong("Amount", amount);
        tag.putLong("Capacity", capacity);
        tag.putBoolean("Pipe", pipe);
        tag.putInt("Heat", boilerHeat);
        tag.putInt("Engines", boilerEngines);
        return tag;
    }

    public static FluidReading load(CompoundTag tag) {
        if (!tag.contains("Fluid"))
            return NONE;
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("Fluid"));
        Fluid fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(id);
        return new FluidReading(fluid, tag.getLong("Amount"), tag.getLong("Capacity"), tag.getBoolean("Pipe"),
            tag.getInt("Heat"), tag.getInt("Engines"));
    }
}
