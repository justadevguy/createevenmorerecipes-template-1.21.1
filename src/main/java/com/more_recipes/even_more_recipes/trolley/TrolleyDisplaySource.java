package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * What a Display Link shows for a Trolley Detector, Cargo Detector or Merge Gate (trolleys counted, the last address and how many items it carried),
 * for a Line Monitor (trolleys in flight against the limit, arrivals per minute), for a Fluid Detector (mB and fluid of the last Tanker Trolley)
 * for an Upgrade Bench (upgrades changed) or for a station (stacks moved, a Fluid Station: mB moved; an Addressed Station or Package Stop adds the last address it unloaded).
 */
public class TrolleyDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.FILL) {
            MutableComponent fill = Component.translatable("createevenmorerecipes.trolley.control.fill_last", control.lastFill());
            if (stats.maxRows() < 2)
                return List.of(fill);
            return List.of(fill, Component.translatable("createevenmorerecipes.trolley.control.passed", control.passed()));
        }
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.FLUID) {
            MutableComponent fluid = Component.translatable("createevenmorerecipes.trolley.fluid_detector.last", control.lastMb(), control.lastFluidName());
            if (stats.maxRows() < 2)
                return List.of(fluid);
            return List.of(fluid, Component.translatable("createevenmorerecipes.trolley.control.passed", control.passed()));
        }
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.MONITOR) {
            MutableComponent flight = Component.translatable("createevenmorerecipes.trolley.monitor.flight", control.flight(), control.maxFlight());
            if (stats.maxRows() < 2)
                return List.of(flight);
            return List.of(flight, Component.translatable("createevenmorerecipes.trolley.monitor.rate", control.rate()));
        }
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.WEAR) {
            MutableComponent wear = Component.translatable("createevenmorerecipes.trolley.wear", control.lastWear());
            if (stats.maxRows() < 2)
                return List.of(wear);
            return List.of(wear, Component.translatable("createevenmorerecipes.trolley.odometer", control.lastOdometer()));
        }
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.DISPATCH) {
            if (control.flight() < 0)
                return List.of(Component.translatable("createevenmorerecipes.trolley.dispatch.none"));
            return dispatchLines(stats, control.flight(), control.maxFlight(), control.rate());
        }
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control && control.kind() == ControlKind.TRAIN_BOARD) {
            MutableComponent train = Component.translatable("createevenmorerecipes.trolley.train.last", control.lastWagons(), control.lastItems());
            if (stats.maxRows() < 2)
                return List.of(train);
            return List.of(train, Component.translatable("createevenmorerecipes.logistics2.tube.last", shown(control.lastAddress())));
        }
        if (context.getSourceBlockEntity() instanceof TrainYardBlockEntity yard)
            return List.of(Component.translatable("createevenmorerecipes.trolley.train.wagons", yard.wagons(), Trolleys.MAX_WAGONS));
        if (context.getSourceBlockEntity() instanceof FreightBoardBlockEntity board)
            return board.displayLines(Math.max(1, stats.maxRows()));
        if (context.getSourceBlockEntity() instanceof CrossDockBlockEntity cross)
            return List.of(Component.translatable("createevenmorerecipes.trolley.cross.split", cross.split()));
        if (context.getSourceBlockEntity() instanceof ShortageAlarmBlockEntity alarm)
            return List.of(Component.translatable("createevenmorerecipes.trolley.shortage.count", alarm.missing()));
        if (context.getSourceBlockEntity() instanceof FreightRequesterBlockEntity requester)
            return List.of(Component.translatable("createevenmorerecipes.trolley.requester.orders", requester.orders()));
        if (context.getSourceBlockEntity() instanceof DispatchControllerBlockEntity controller)
            return dispatchLines(stats, controller.pending(), controller.parked(), controller.sentPerMinute());
        if (context.getSourceBlockEntity() instanceof LubricatorArmBlockEntity arm)
            return List.of(Component.translatable("createevenmorerecipes.trolley.lubricator.oiled", arm.oiled()));
        if (context.getSourceBlockEntity() instanceof ServiceBayBlockEntity bay)
            return List.of(Component.translatable("createevenmorerecipes.trolley.service.done", bay.itemsMoved()));
        if (context.getSourceBlockEntity() instanceof TransshipmentDockBlockEntity dock)
            return List.of(Component.translatable("createevenmorerecipes.trolley.station.moved", dock.stacksMoved()));
        if (context.getSourceBlockEntity() instanceof RailControlBlockEntity control) {
            MutableComponent count = Component.translatable("createevenmorerecipes.trolley.control.passed", control.passed());
            if (stats.maxRows() < 2)
                return List.of(count);
            MutableComponent last = Component.translatable("createevenmorerecipes.logistics2.tube.last", shown(control.lastAddress()));
            if (stats.maxRows() < 3)
                return List.of(count, last);
            return List.of(count, last, Component.translatable("createevenmorerecipes.trolley.control.items", control.lastItems()));
        }
        if (context.getSourceBlockEntity() instanceof FluidStationBlockEntity fluidStation)
            return List.of(Component.translatable("createevenmorerecipes.trolley.fluid_station.moved", fluidStation.itemsMoved()));
        if (context.getSourceBlockEntity() instanceof UpgradeBenchBlockEntity bench)
            return List.of(Component.translatable("createevenmorerecipes.trolley.bench.changed", bench.itemsMoved()));
        if (context.getSourceBlockEntity() instanceof LoadingStationBlockEntity station) {
            MutableComponent moved = Component.translatable("createevenmorerecipes.trolley.station.moved", station.itemsMoved());
            if (stats.maxRows() < 2 || !(station instanceof AddressedStationBlockEntity addressed) || addressed.lastAddress().isEmpty())
                return List.of(moved);
            return List.of(moved, Component.translatable("createevenmorerecipes.logistics2.tube.last", addressed.lastAddress()));
        }
        return EMPTY;
    }

    private static List<MutableComponent> dispatchLines(DisplayTargetStats stats, int pending, int parked, int rate) {
        List<MutableComponent> lines = List.of(Component.translatable("createevenmorerecipes.trolley.dispatch.pending", pending),
            Component.translatable("createevenmorerecipes.trolley.dispatch.parked", parked),
            Component.translatable("createevenmorerecipes.trolley.dispatch.rate", rate));
        return lines.subList(0, Math.max(1, Math.min(lines.size(), stats.maxRows())));
    }

    private static Component shown(String address) {
        return address.isEmpty() ? Component.translatable("createevenmorerecipes.logistics2.tube.no_address") : Component.literal(address);
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
