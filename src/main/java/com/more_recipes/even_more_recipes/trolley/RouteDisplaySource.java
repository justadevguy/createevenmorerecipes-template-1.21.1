package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/**
 * What a Display Link shows for a part that holds a routed trolley: its next stop and how far along the route it is. A
 * station or Waypoint Post shows the trolley it holds, a depot its first stored trolley (a Timetable Depot with no
 * trolley shows the Route Card in its slot).
 */
public class RouteDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        RouteData data = routeOf(context.getSourceBlockEntity());
        if (data == null)
            return List.of(Component.translatable("createevenmorerecipes.trolley.route.none"));
        List<MutableComponent> rows = new ArrayList<>();
        rows.add(Component.translatable("createevenmorerecipes.trolley.route.display.next", RouteCards.describe(data.next())));
        if (stats.maxRows() >= 2)
            rows.add(Component.translatable("createevenmorerecipes.trolley.route.display.progress", data.index() + 1, data.stops().size()));
        if (stats.maxRows() >= 3)
            rows.add(Component.translatable(data.loop() ? "createevenmorerecipes.trolley.route.loop_word"
                : "createevenmorerecipes.trolley.route.oneway_word"));
        return rows;
    }

    private static RouteData routeOf(Object source) {
        ItemStack trolley = ItemStack.EMPTY;
        RouteData fallback = null;
        if (source instanceof LoadingStationBlockEntity station)
            trolley = station.heldTrolley();
        else if (source instanceof TransshipmentDockBlockEntity dock)
            trolley = dock.firstTrolley();
        else if (source instanceof WaypointPostBlockEntity post)
            trolley = post.heldTrolley();
        else if (source instanceof TrolleyDepotBlockEntity depot) {
            trolley = depot.firstTrolley();
            if (depot instanceof TimetableDepotBlockEntity timetable)
                fallback = timetable.cardRoute();
        }
        RouteData data = trolley.isEmpty() ? null : Routes.of(trolley);
        if (data == null || data.isEmpty())
            data = fallback;
        return data == null || data.isEmpty() ? null : data;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
