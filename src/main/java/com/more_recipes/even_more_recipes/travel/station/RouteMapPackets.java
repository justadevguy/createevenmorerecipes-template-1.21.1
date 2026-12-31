package com.more_recipes.even_more_recipes.travel.station;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.travel.BoardingStationBlockEntity;
import com.more_recipes.even_more_recipes.travel.Journeys;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The Route Map Table sends the stations around it to the client, which draws them. */
public final class RouteMapPackets {

    private static final int MAX_STATIONS = 48;

    private RouteMapPackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Map.TYPE, Map.CODEC, RouteMapPackets::handle);
    }

    /** One station: its offset from the table, the rail distance from the home station and the line changes. */
    public record Stop(String name, int dx, int dz, int blocks, int changes) {
        static final StreamCodec<ByteBuf, Stop> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Stop::name,
            ByteBufCodecs.VAR_INT, Stop::dx,
            ByteBufCodecs.VAR_INT, Stop::dz,
            ByteBufCodecs.VAR_INT, Stop::blocks,
            ByteBufCodecs.VAR_INT, Stop::changes,
            Stop::new);
    }

    /** The first stop is the home station. */
    public record Map(List<Stop> stops) implements CustomPacketPayload {
        public static final Type<Map> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "route_map"));
        static final StreamCodec<ByteBuf, Map> CODEC =
            StreamCodec.composite(Stop.CODEC.apply(ByteBufCodecs.list()), Map::stops, Map::new);

        @Override
        public Type<Map> type() {
            return TYPE;
        }
    }

    static void open(ServerPlayer player, BlockPos table, BlockPos station) {
        if (!(player.level().getBlockEntity(station) instanceof BoardingStationBlockEntity home))
            return;
        List<Stop> stops = new ArrayList<>();
        stops.add(stop(table, home, 0, 0));
        for (Journeys.Reach reach : Journeys.destinations(player.level(), station)) {
            if (stops.size() >= MAX_STATIONS)
                break;
            stops.add(stop(table, reach.station(), reach.blocks(), reach.changes()));
        }
        PacketDistributor.sendToPlayer(player, new Map(stops));
    }

    private static Stop stop(BlockPos table, BoardingStationBlockEntity station, int blocks, int changes) {
        BlockPos pos = station.getBlockPos();
        return new Stop(station.stationName(), pos.getX() - table.getX(), pos.getZ() - table.getZ(), blocks, changes);
    }

    private static void handle(Map packet, IPayloadContext context) {
        context.enqueueWork(() -> com.more_recipes.even_more_recipes.travel.client.RouteMapScreen.open(packet));
    }
}
