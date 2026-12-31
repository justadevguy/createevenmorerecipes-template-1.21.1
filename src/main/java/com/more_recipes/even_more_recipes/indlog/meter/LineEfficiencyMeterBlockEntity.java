package com.more_recipes.even_more_recipes.indlog.meter;

import java.util.List;

import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Line Efficiency Meter: reports on the Production Ports (Line Feeders, Fluid Production Ports) it touches. The ports
 * count their own status time on status changes and packages sent (events, see {@code ProductionPortBlockEntity#timePercents}),
 * so the meter only reads up to six neighbours every {@link #REFRESH} ticks, never an area.
 * <ul>
 * <li>Supplied: share of the time the machines had their ingredients (Stocked, Requested); Starved: waiting for
 * stock; Idle: no machine, recipe or Frogport, or paused. Averaged over the ports it touches.</li>
 * <li>Per minute: items its ports sent in the last minute; Cycles: output packages since they were placed;
 * Blocked: ports whose output has been waiting for the Frogport.</li>
 * <li>Redstone and comparator signal: the supplied share, 0 to 15.</li>
 * </ul>
 */
public class LineEfficiencyMeterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int REFRESH = 20;

    /** One reading of the touching ports. */
    public record Reading(int ports, int supplied, int starved, int idle, int perMinute, int cycles, int blocked) {
        public static final Reading NONE = new Reading(0, 0, 0, 0, 0, 0, 0);
    }

    private Reading reading = Reading.NONE;
    private int signal;
    private int timer;

    public LineEfficiencyMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        timer = Math.floorMod(pos.hashCode(), REFRESH);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Reading reading() {
        return reading;
    }

    /** Redstone and comparator signal: the supplied share of the time scaled to 0 to 15. */
    public int signal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < REFRESH)
            return;
        timer = 0;
        Reading now = read();
        int newSignal = now.ports() == 0 ? 0 : Math.max(0, Math.min(15, (now.supplied() * 15 + 50) / 100));
        boolean changed = !now.equals(reading) || newSignal != signal;
        boolean signalChanged = newSignal != signal;
        reading = now;
        signal = newSignal;
        if (changed)
            sendData();
        if (signalChanged) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    private Reading read() {
        int ports = 0, supplied = 0, starved = 0, idle = 0, perMinute = 0, cycles = 0, blocked = 0;
        for (Direction side : Direction.values()) {
            if (!(level.getBlockEntity(worldPosition.relative(side)) instanceof ProductionPortBlockEntity port))
                continue;
            int[] share = port.timePercents();
            ports++;
            supplied += share[0];
            starved += share[1];
            idle += share[2];
            perMinute += port.producedLastMinute();
            cycles += port.cycles();
            if (port.isOutputBlocked())
                blocked++;
        }
        if (ports == 0)
            return Reading.NONE;
        return new Reading(ports, supplied / ports, starved / ports, idle / ports, perMinute, cycles, blocked);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putIntArray("Reading", new int[] {reading.ports(), reading.supplied(), reading.starved(), reading.idle(),
            reading.perMinute(), reading.cycles(), reading.blocked()});
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        int[] saved = tag.getIntArray("Reading");
        reading = saved.length >= 7
            ? new Reading(saved[0], saved[1], saved[2], saved[3], saved[4], saved[5], saved[6]) : Reading.NONE;
        signal = tag.getInt("Signal");
    }

    /** "83% supplied, 7% starved, 10% idle, 120/min" (shared by goggles and the Display Source). */
    public static Component summary(Reading reading) {
        return Component.translatable("createevenmorerecipes.line_efficiency_meter.summary", reading.supplied(),
            reading.starved(), reading.idle(), reading.perMinute());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.line_efficiency_meter")));
        if (reading.ports() == 0) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.line_efficiency_meter.no_ports")
                .withStyle(ChatFormatting.GRAY)));
            return true;
        }
        tooltip.add(line("ports", reading.ports(), ChatFormatting.WHITE));
        tooltip.add(line("supplied", reading.supplied() + "%", ChatFormatting.GREEN));
        tooltip.add(line("starved", reading.starved() + "%", ChatFormatting.GOLD));
        tooltip.add(line("idle", reading.idle() + "%", ChatFormatting.GRAY));
        tooltip.add(line("per_minute", reading.perMinute(), ChatFormatting.WHITE));
        tooltip.add(line("cycles", reading.cycles(), ChatFormatting.WHITE));
        if (reading.blocked() > 0)
            tooltip.add(line("blocked", reading.blocked(), ChatFormatting.RED));
        return true;
    }

    private static Component line(String key, Object value, ChatFormatting colour) {
        return Component.literal("    ").append(Component.translatable("createevenmorerecipes.line_efficiency_meter." + key)
            .withStyle(ChatFormatting.GRAY)).append(" ").append(Component.literal(String.valueOf(value)).withStyle(colour));
    }
}
