package com.more_recipes.even_more_recipes.travel;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The departure board of a Boarding Station: its name and seats, the last departure, then the stations it can reach. */
public class RiderDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof BoardingStationBlockEntity station) || station.getLevel() == null)
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.travel.board.head", station.stationName(), station.seatCount()));
        if (!station.lastDestination().isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.travel.board.last", station.lastDestination()));
        if (lines.size() < stats.maxRows())
            for (RiderRoutes.Stop stop : RiderRoutes.stations(station.getLevel(), station.getBlockPos())) {
                if (lines.size() >= stats.maxRows())
                    break;
                lines.add(Component.translatable("createevenmorerecipes.travel.board.row", stop.station().stationName(), stop.route().length));
            }
        return lines.subList(0, Math.min(lines.size(), Math.max(1, stats.maxRows())));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 100;
    }
}
