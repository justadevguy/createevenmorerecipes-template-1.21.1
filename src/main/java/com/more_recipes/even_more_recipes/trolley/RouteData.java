package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * A route: the stops a trolley visits in order. It is the data component {@link Trolleys#ROUTE} of a Route Card (the list
 * as written, {@code index} 0) and of a trolley (the stops left to visit: {@code index} is the next stop). A stop is the
 * position of a rail part that ends a route (station, depot, buffer, Waypoint Post) plus what to show for it.
 *
 * @param loop true: after the last stop the trolley starts again at the first; false: the route ends and the trolley goes
 *             back to routing by its cargo (to the nearest depot when empty)
 */
public record RouteData(List<Stop> stops, int index, boolean loop) {

    /** Most stops on one card. */
    public static final int MAX_STOPS = 16;

    /**
     * @param kind    the translation key of the block's name; {@code label} its address when it has one, else ""
     * @param cond    the stop condition ({@link StopConditions}: 0 none, 1 wait, 2 until loaded, 3 until empty)
     * @param seconds the wait of {@code cond} 1
     */
    public record Stop(BlockPos pos, String kind, String label, int cond, int seconds) {
        public static final Codec<Stop> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(Stop::pos),
            Codec.STRING.optionalFieldOf("kind", "").forGetter(Stop::kind),
            Codec.STRING.optionalFieldOf("label", "").forGetter(Stop::label),
            Codec.INT.optionalFieldOf("cond", 0).forGetter(Stop::cond),
            Codec.INT.optionalFieldOf("seconds", 0).forGetter(Stop::seconds)).apply(i, Stop::new));
        public static final StreamCodec<ByteBuf, Stop> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Stop::pos, ByteBufCodecs.STRING_UTF8, Stop::kind, ByteBufCodecs.STRING_UTF8, Stop::label,
            ByteBufCodecs.VAR_INT, Stop::cond, ByteBufCodecs.VAR_INT, Stop::seconds, Stop::new);

        /** A stop with no condition. */
        public Stop(BlockPos pos, String kind, String label) {
            this(pos, kind, label, StopConditions.NONE, 0);
        }

        public Stop withCondition(int cond, int seconds) {
            return new Stop(pos, kind, label, cond, seconds);
        }
    }

    public static final Codec<RouteData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Stop.CODEC.listOf().fieldOf("stops").forGetter(RouteData::stops),
        Codec.INT.optionalFieldOf("index", 0).forGetter(RouteData::index),
        Codec.BOOL.optionalFieldOf("loop", false).forGetter(RouteData::loop)).apply(i, RouteData::new));
    public static final StreamCodec<ByteBuf, RouteData> STREAM_CODEC = StreamCodec.composite(
        Stop.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_STOPS)), RouteData::stops, ByteBufCodecs.VAR_INT, RouteData::index,
        ByteBufCodecs.BOOL, RouteData::loop, RouteData::new);

    public RouteData {
        stops = List.copyOf(stops);
        index = stops.isEmpty() ? 0 : Math.floorMod(index, stops.size());
    }

    public static RouteData empty() {
        return new RouteData(List.of(), 0, false);
    }

    public boolean isEmpty() {
        return stops.isEmpty();
    }

    /** The stop to go to next (null when there is none). */
    public Stop next() {
        return stops.isEmpty() ? null : stops.get(index);
    }

    /** This route as the start of a run: the same stops from the first. */
    public RouteData restarted() {
        return new RouteData(stops, 0, loop);
    }

    /** The route after the next stop was reached; null when that was the last stop of a route that does not loop. */
    public RouteData advanced() {
        if (index + 1 < stops.size())
            return new RouteData(stops, index + 1, loop);
        return loop ? new RouteData(stops, 0, true) : null;
    }

    public RouteData withStop(Stop stop) {
        List<Stop> list = new ArrayList<>(stops);
        list.add(stop);
        return new RouteData(list, index, loop);
    }

    /** The stop at {@code i} replaced. */
    public RouteData withStopAt(int i, Stop stop) {
        List<Stop> list = new ArrayList<>(stops);
        list.set(i, stop);
        return new RouteData(list, index, loop);
    }

    public RouteData withLoop(boolean value) {
        return new RouteData(stops, index, value);
    }

    /** A one-stop route (a Rail Call Button's call). */
    public static RouteData single(Stop stop) {
        return new RouteData(List.of(stop), 0, false);
    }
}
