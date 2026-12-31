package com.more_recipes.even_more_recipes.travel;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The destination picker: the server sends the reachable stations, the client answers with the chosen one. */
public final class RiderPackets {

    private static final int MAX_STOPS = 64;

    private RiderPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(Open.TYPE, Open.CODEC, RiderPackets::handleOpen);
        registrar.playToServer(Ride.TYPE, Ride.CODEC, RiderPackets::handleRide);
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    public record Destination(BlockPos pos, String name, int blocks, int changes) {
        static final StreamCodec<ByteBuf, Destination> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Destination::pos,
            ByteBufCodecs.STRING_UTF8, Destination::name,
            ByteBufCodecs.VAR_INT, Destination::blocks,
            ByteBufCodecs.VAR_INT, Destination::changes,
            Destination::new);
    }

    public record Open(BlockPos station, String name, List<Destination> destinations) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(rl("rider_picker"));
        static final StreamCodec<ByteBuf, Open> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Open::station,
            ByteBufCodecs.STRING_UTF8, Open::name,
            Destination.CODEC.apply(ByteBufCodecs.list()), Open::destinations,
            Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    public record Ride(BlockPos station, BlockPos destination) implements CustomPacketPayload {
        public static final Type<Ride> TYPE = new Type<>(rl("rider_ride"));
        static final StreamCodec<ByteBuf, Ride> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Ride::station,
            BlockPos.STREAM_CODEC, Ride::destination,
            Ride::new);

        @Override
        public Type<Ride> type() {
            return TYPE;
        }
    }

    static void openPicker(ServerPlayer player, BoardingStationBlockEntity station) {
        if (player.isPassenger())
            return;
        List<Destination> list = new ArrayList<>();
        for (Journeys.Reach reach : Journeys.destinations(player.level(), station.getBlockPos())) {
            list.add(new Destination(reach.station().getBlockPos(), reach.station().stationName(), reach.blocks(), reach.changes()));
            if (list.size() >= MAX_STOPS)
                break;
        }
        if (list.isEmpty()) {
            Rides.say(player, "no_destinations");
            return;
        }
        PacketDistributor.sendToPlayer(player, new Open(station.getBlockPos(), station.stationName(), list));
    }

    private static void handleOpen(Open packet, IPayloadContext context) {
        context.enqueueWork(() -> com.more_recipes.even_more_recipes.travel.client.DestinationScreen.open(packet));
    }

    private static void handleRide(Ride packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.level().isLoaded(packet.station())
                && player.level().getBlockEntity(packet.station()) instanceof BoardingStationBlockEntity station)
                Rides.rideTo(player, station, packet.destination());
        });
    }
}
