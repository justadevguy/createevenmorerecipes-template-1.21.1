package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The brain of a line. Every {@value #CYCLE} ticks it walks the line's cached part list (no area scan): Demand Stations
 * that ask are served, most urgent and longest waiting first, from the nearest depot, buffer, hangar or Parking Yard
 * that stores a fitting trolley (highest Priority Tag first); then empty trolleys idle for {@value #IDLE_SECONDS} s at a
 * Load station are sent home. At most {@value #MAX_PLANS} routes are planned per cycle.
 */
public class DispatchControllerBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int CYCLE = 20;
    public static final int IDLE_SECONDS = 30;
    public static final int MAX_PLANS = 8;

    /** Game times of the dispatches of the last minute. */
    private final ArrayDeque<Long> sends = new ArrayDeque<>();
    private boolean autoReturn = true;
    private int pending;
    private int parked;
    private int rate;

    public DispatchControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int pending() {
        return pending;
    }

    public int parked() {
        return parked;
    }

    public int sentPerMinute() {
        return rate;
    }

    boolean toggleReturn() {
        autoReturn = !autoReturn;
        setChanged();
        sendData();
        return autoReturn;
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((level.getGameTime() + worldPosition.asLong()) % CYCLE != 0)
            return;
        if (level.hasNeighborSignal(worldPosition))
            return;
        cycle();
    }

    private void cycle() {
        PneumaticNetwork network = network();
        List<DemandStationBlockEntity> demands = new ArrayList<>();
        List<TrolleyDepotBlockEntity> depots = new ArrayList<>();
        List<LoadingStationBlockEntity> idle = new ArrayList<>();
        int stored = 0;
        for (long key : network.partPositions()) {
            BlockPos pos = BlockPos.of(key);
            if (!level.isLoaded(pos))
                continue;
            BlockEntity part = level.getBlockEntity(pos);
            if (part instanceof TrolleyDepotBlockEntity depot) {
                depots.add(depot);
                stored += depot.count();
            } else if (part instanceof LoadingStationBlockEntity station) {
                if (station instanceof DemandStationBlockEntity demand) {
                    if (demand.wants())
                        demands.add(demand);
                    else
                        demand.stopWanting();
                }
                if (autoReturn && station.isIdleEmpty(IDLE_SECONDS * 20L))
                    idle.add(station);
            }
        }
        demands.sort(Comparator.<DemandStationBlockEntity>comparingInt(d -> -d.priority())
            .thenComparingLong(DemandStationBlockEntity::wantingSince)
            .thenComparingLong(d -> d.getBlockPos().asLong()));
        int plans = 0;
        int unmet = 0;
        for (DemandStationBlockEntity demand : demands) {
            boolean served = false;
            depots.sort(byDistance(demand.getBlockPos()));
            RouteData.Stop stop = Routes.stopOf(demand);
            for (TrolleyDepotBlockEntity depot : depots) {
                if (served || plans >= MAX_PLANS)
                    break;
                if (!depot.hasMatch(demand::wantsTrolley))
                    continue;
                plans++;
                if (depot.dispatchMatching(demand::wantsTrolley, stop)) {
                    served = true;
                    sends.add(level.getGameTime());
                    demand.stopWanting();
                }
            }
            if (!served)
                unmet++;
        }
        for (LoadingStationBlockEntity station : idle) {
            if (plans >= MAX_PLANS)
                break;
            depots.sort(byDistance(station.getBlockPos()));
            TrolleyDepotBlockEntity home = home(depots);
            if (home == null)
                break;
            plans++;
            if (station.sendHome(Routes.stopOf(home)))
                sends.add(level.getGameTime());
        }
        while (!sends.isEmpty() && level.getGameTime() - sends.peek() >= 1200)
            sends.poll();
        update(unmet, stored, sends.size());
    }

    private static Comparator<TrolleyDepotBlockEntity> byDistance(BlockPos from) {
        return Comparator.<TrolleyDepotBlockEntity>comparingDouble(d -> d.getBlockPos().distSqr(from))
            .thenComparingLong(d -> d.getBlockPos().asLong());
    }

    /** The nearest Parking Yard with room, else the nearest depot with room (not a Timetable Depot, which sends on at once). */
    private static TrolleyDepotBlockEntity home(List<TrolleyDepotBlockEntity> sorted) {
        TrolleyDepotBlockEntity fallback = null;
        for (TrolleyDepotBlockEntity depot : sorted) {
            if (!depot.hasRoom() || depot instanceof TimetableDepotBlockEntity)
                continue;
            if (depot instanceof ParkingYardBlockEntity)
                return depot;
            if (fallback == null)
                fallback = depot;
        }
        return fallback;
    }

    private void update(int unmet, int stored, int perMinute) {
        if (unmet == pending && stored == parked && perMinute == rate)
            return;
        boolean signal = Math.min(15, unmet) != Math.min(15, pending);
        pending = unmet;
        parked = stored;
        rate = perMinute;
        if (signal)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("AutoReturn", autoReturn);
        tag.putInt("Pending", pending);
        tag.putInt("Parked", parked);
        tag.putInt("Rate", rate);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        autoReturn = !tag.contains("AutoReturn") || tag.getBoolean("AutoReturn");
        pending = tag.getInt("Pending");
        parked = tag.getInt("Parked");
        rate = tag.getInt("Rate");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.dispatch.return."
            + (autoReturn ? "on" : "off"))).withStyle(ChatFormatting.AQUA));
        for (Component line : List.of(Component.translatable("createevenmorerecipes.trolley.dispatch.pending", pending),
            Component.translatable("createevenmorerecipes.trolley.dispatch.parked", parked),
            Component.translatable("createevenmorerecipes.trolley.dispatch.rate", rate)))
            tooltip.add(Component.literal("    ").append(line).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
