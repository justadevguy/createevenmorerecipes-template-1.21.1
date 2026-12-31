package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.HashSet;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to client packets of the Pneumatic Tubes: a flight starts, a flight ends early. */
public final class PneumaticPackets {

    private PneumaticPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(Start.TYPE, Start.CODEC, PneumaticPackets::handleStart);
        registrar.playToClient(Remove.TYPE, Remove.CODEC, PneumaticPackets::handleRemove);
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /** A stack started its flight (the record as it was at that moment). */
    public record Start(long id, ItemStack stack, byte[] route, BlockPos origin, float speed, float d) implements CustomPacketPayload {
        public static final Type<Start> TYPE = new Type<>(rl("pneumatic_start"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Start> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, Start::id,
            ItemStack.STREAM_CODEC, Start::stack,
            ByteBufCodecs.BYTE_ARRAY, Start::route,
            BlockPos.STREAM_CODEC, Start::origin,
            ByteBufCodecs.FLOAT, Start::speed,
            ByteBufCodecs.FLOAT, Start::d,
            Start::new);

        static Start of(TubeItem item) {
            return new Start(item.id, item.stack, item.route, item.origin, item.speed, item.d);
        }

        @Override
        public Type<Start> type() {
            return TYPE;
        }
    }

    /** A flight ended before its destination (the tube holding the stack was broken). */
    public record Remove(long id) implements CustomPacketPayload {
        public static final Type<Remove> TYPE = new Type<>(rl("pneumatic_remove"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Remove> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_LONG, Remove::id, Remove::new);

        @Override
        public Type<Remove> type() {
            return TYPE;
        }
    }

    /** Sends the flight to every player tracking a chunk its route crosses (once each). */
    public static void sendStart(ServerLevel level, TubeItem item) {
        send(level, item, new Start(item.id, item.stack, item.route, item.origin, item.speed, item.d));
    }

    static void sendRemove(ServerLevel level, TubeItem item) {
        send(level, item, new Remove(item.id));
    }

    private static void send(ServerLevel level, TubeItem item, CustomPacketPayload payload) {
        Set<ServerPlayer> players = new HashSet<>();
        long last = Long.MIN_VALUE;
        for (int k = 0; k <= item.length(); k++) {
            BlockPos pos = item.nodePos(k);
            long chunk = ChunkPos.asLong(pos);
            if (chunk == last)
                continue;
            last = chunk;
            players.addAll(level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false));
        }
        for (ServerPlayer player : players)
            PacketDistributor.sendToPlayer(player, payload);
    }

    private static void handleStart(Start packet, IPayloadContext context) {
        TubeItem item = new TubeItem(packet.id(), packet.stack(), packet.route(), packet.origin(), packet.speed(), packet.d());
        context.enqueueWork(() -> {
            if (context.player().level() != null)
                ClientFlights.replace(item, context.player().level().getGameTime());
        });
    }

    private static void handleRemove(Remove packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientFlights.remove(packet.id()));
    }
}
