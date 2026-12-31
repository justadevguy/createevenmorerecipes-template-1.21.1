package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.HashSet;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import io.netty.buffer.ByteBuf;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to client: a Package Cannon fired (clients draw the package along the arc; nothing else is sent). */
public final class CannonPackets {

    private CannonPackets() {}

    private static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.of(
        (buf, v) -> {
            buf.writeDouble(v.x);
            buf.writeDouble(v.y);
            buf.writeDouble(v.z);
        },
        buf -> new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Shot.TYPE, Shot.CODEC, CannonPackets::handle);
    }

    /** One shot: the package, the arc's ends (global points) and top height, and its flight time in ticks. */
    public record Shot(long id, ItemStack stack, Vec3 from, Vec3 to, float height, int ticks) implements CustomPacketPayload {
        public static final Type<Shot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cannon_shot"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Shot> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, Shot::id,
            ItemStack.STREAM_CODEC, Shot::stack,
            VEC3, Shot::from,
            VEC3, Shot::to,
            ByteBufCodecs.FLOAT, Shot::height,
            ByteBufCodecs.VAR_INT, Shot::ticks,
            Shot::new);

        @Override
        public Type<Shot> type() {
            return TYPE;
        }
    }

    /**
     * To every player tracking the cannon's chunk, the net's chunk or the chunk under the arc's top (once each). On a
     * Sable sub-level the block chunks are plot chunks, so the arc's global ends are added too.
     */
    static void sendShot(ServerLevel level, BlockPos cannon, BlockPos net, Shot shot) {
        Set<ServerPlayer> players = new HashSet<>();
        Set<Long> chunks = new HashSet<>();
        Vec3 mid = shot.from().lerp(shot.to(), 0.5);
        for (BlockPos pos : new BlockPos[] { cannon, net, BlockPos.containing(shot.from()), BlockPos.containing(shot.to()),
            BlockPos.containing(mid) }) {
            ChunkPos chunk = new ChunkPos(pos);
            if (chunks.add(chunk.toLong()))
                players.addAll(level.getChunkSource().chunkMap.getPlayers(chunk, false));
        }
        for (ServerPlayer player : players)
            PacketDistributor.sendToPlayer(player, shot);
    }

    private static void handle(Shot shot, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level() != null)
                ClientShots.add(shot, context.player().level().getGameTime());
        });
    }
}
