package com.more_recipes.even_more_recipes.parallel.routing;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Client → server packets of the route screen. Handlers run on the server thread (NeoForge's default). */
public final class RoutePackets {

    private RoutePackets() {}

    public static void register(PayloadRegistrar registrar) {
        registrar.playToServer(Configure.TYPE, Configure.CODEC, RoutePackets::handleConfigure);
        registrar.playToServer(Open.TYPE, Open.CODEC, RoutePackets::handleOpen);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /** The screen of route {@code index} of the machine at {@code pos} closed with these settings. */
    public record Configure(BlockPos pos, int index, LaneRoute route) implements CustomPacketPayload {
        public static final Type<Configure> TYPE = new Type<>(id("route_configure"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Configure> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Configure::pos, ByteBufCodecs.VAR_INT, Configure::index,
            LaneRoute.STREAM_CODEC, Configure::route, Configure::new);

        @Override
        public Type<Configure> type() {
            return TYPE;
        }
    }

    /** The screen's lane arrows: open route {@code index} of the machine at {@code pos} instead. */
    public record Open(BlockPos pos, int index) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(id("route_open"));
        public static final StreamCodec<FriendlyByteBuf, Open> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Open::pos, ByteBufCodecs.VAR_INT, Open::index, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    private static void handleConfigure(Configure packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        RoutedMachine machine = RoutedMachines.reachable(player, packet.pos());
        if (machine == null || packet.index() < 0 || packet.index() >= machine.routeCount())
            return;
        LaneRoute route = packet.route();
        route = LaneRoute.of(route.filter(), machine.routesOutput() ? route.output() : "",
            machine.routesResult() ? route.result() : Items.AIR);
        machine.setRoute(packet.index(), route);
    }

    private static void handleOpen(Open packet, IPayloadContext ctx) {
        if (ctx.player() instanceof ServerPlayer player)
            RoutedMachines.open(player, packet.pos(), packet.index());
    }
}
