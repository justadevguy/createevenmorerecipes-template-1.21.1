package com.more_recipes.even_more_recipes.util.screen;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The one packet pair of every {@link ScreenHost}: the server sends the screen's data, the client sends presses back. */
public final class ScreenPackets {

    /** Asks for fresh data; no host sees it. */
    public static final int REFRESH = 0;
    public static final double REACH = 12;

    private ScreenPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(Open.TYPE, Open.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.util.screen.client.ClientScreens.open(packet.data())));
        registrar.playToServer(Press.TYPE, Press.CODEC, ScreenPackets::press);
    }

    /** True when the block is loaded and near enough, also when either end rides a Sable sub-level. */
    public static boolean reaches(ServerPlayer player, BlockPos pos) {
        return player.serverLevel().isLoaded(pos)
            && SableCompat.distanceSqr(player.level(), player.position(), Vec3.atCenterOf(pos)) <= REACH * REACH;
    }

    public static void open(ServerPlayer player, BlockPos pos, ScreenHost host) {
        CompoundTag data = new CompoundTag();
        data.putLong("Pos", pos.asLong());
        data.putString("Screen", host.screenId());
        host.screenData(data);
        PacketDistributor.sendToPlayer(player, new Open(data));
    }

    private static void press(Press packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && reaches(player, packet.pos())
                && player.level().getBlockEntity(packet.pos()) instanceof ScreenHost host && host.mayUse(player)) {
                if (packet.action() != REFRESH)
                    host.press(player, packet.action(), packet.value(), packet.text());
                open(player, packet.pos(), host);
            }
        });
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    public record Open(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Open> TYPE = ScreenPackets.type("screen_open");
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, Open::data, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    public record Press(BlockPos pos, int action, int value, String text) implements CustomPacketPayload {
        public static final Type<Press> TYPE = ScreenPackets.type("screen_press");
        public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Press::pos, ByteBufCodecs.VAR_INT, Press::action, ByteBufCodecs.INT, Press::value,
            ByteBufCodecs.stringUtf8(64), Press::text, Press::new);

        @Override
        public Type<Press> type() {
            return TYPE;
        }
    }
}
