package com.more_recipes.even_more_recipes.kinetic.goggles;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.kinetic.goggles.client.KineticGogglesClient;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkHistory;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Snapshot;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * The Kinetic Goggles' two packets: the client asks to watch the network of the block it looks at
 * ({@link WatchNetwork}, at most once per second), and the server answers with the graph ({@link NetworkGraph}).
 */
public final class GogglesPackets {

    /** How far from the block a watching player may be (squared). Create's own reach is 4.5-5 blocks. */
    public static final double REACH_SQR = 12 * 12;
    /** Ticks between two answered requests of one player (the client sends one per 20). */
    private static final int MIN_REQUEST_GAP = 10;

    private static final Map<UUID, Long> LAST_REQUEST = new HashMap<>();

    private GogglesPackets() {}

    static void clear() {
        LAST_REQUEST.clear();
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(WatchNetwork.TYPE, WatchNetwork.CODEC, GogglesPackets::handleWatch);
        registrar.playToClient(NetworkGraph.TYPE, NetworkGraph.CODEC, GogglesPackets::handleGraph);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /** Client to server: the player looks at the kinetic block at {@code pos}. */
    public record WatchNetwork(BlockPos pos) implements CustomPacketPayload {
        public static final Type<WatchNetwork> TYPE = new Type<>(id("watch_network"));
        public static final StreamCodec<FriendlyByteBuf, WatchNetwork> CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, WatchNetwork::pos, WatchNetwork::new);

        @Override
        public Type<WatchNetwork> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: the watched network's last samples (oldest first, at most {@value NetworkWatch#WINDOW}), the
     * latest snapshot (capacity, stress, size, accumulators and the top {@value NetworkWatch#TOP_CONSUMERS}
     * consumers) and the block the answer is for.
     */
    public record NetworkGraph(BlockPos pos, long networkId, float[] capacity, float[] stress, CompoundTag snapshotTag)
        implements CustomPacketPayload {

        public static final Type<NetworkGraph> TYPE = new Type<>(id("network_graph"));
        private static final StreamCodec<ByteBuf, float[]> FLOATS = StreamCodec.of((buf, array) -> {
            ByteBufCodecs.VAR_INT.encode(buf, array.length);
            for (float f : array)
                buf.writeFloat(f);
        }, buf -> {
            float[] array = new float[Math.min(ByteBufCodecs.VAR_INT.decode(buf), NetworkWatch.WINDOW)];
            for (int i = 0; i < array.length; i++)
                array[i] = buf.readFloat();
            return array;
        });
        public static final StreamCodec<FriendlyByteBuf, NetworkGraph> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, NetworkGraph::pos,
            ByteBufCodecs.VAR_LONG, NetworkGraph::networkId,
            FLOATS, NetworkGraph::capacity,
            FLOATS, NetworkGraph::stress,
            ByteBufCodecs.COMPOUND_TAG, NetworkGraph::snapshotTag,
            NetworkGraph::new);

        /** The entry's newest {@value NetworkWatch#WINDOW} samples and its snapshot. */
        public static NetworkGraph of(BlockPos pos, NetworkWatch.Entry entry) {
            KineticNetworkHistory history = entry.history;
            int n = Math.min(history.size(), NetworkWatch.WINDOW);
            float[] capacity = new float[n];
            float[] stress = new float[n];
            for (int i = 0; i < n; i++) {
                capacity[i] = history.capacity(n - 1 - i);
                stress[i] = history.stress(n - 1 - i);
            }
            return new NetworkGraph(pos, entry.networkId, capacity, stress, entry.snapshot.write());
        }

        public Snapshot snapshot() {
            return Snapshot.read(snapshotTag);
        }

        @Override
        public Type<NetworkGraph> type() {
            return TYPE;
        }
    }

    private static void handleWatch(WatchNetwork packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        NetworkGraph answer = answer(player, packet.pos());
        if (answer != null)
            PacketDistributor.sendToPlayer(player, answer);
    }

    /** The graph for a player's watch request, or null when the request is refused (no goggles, too far, no network, too fast). */
    public static NetworkGraph answer(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        if (!KineticGoggles.isWearing(player) || !level.isLoaded(pos))
            return null;
        if (SableCompat.distanceSqr(level, player.getEyePosition(), Vec3.atCenterOf(pos)) > REACH_SQR)
            return null;
        long now = level.getGameTime();
        Long last = LAST_REQUEST.put(player.getUUID(), now);
        if (last != null && now >= last && now - last < MIN_REQUEST_GAP)
            return null;
        NetworkWatch.Entry entry = NetworkWatch.watch(level, pos);
        return entry == null ? null : NetworkGraph.of(pos, entry);
    }

    private static void handleGraph(NetworkGraph packet, IPayloadContext ctx) {
        if (FMLEnvironment.dist.isClient())
            KineticGogglesClient.accept(packet);
    }
}
