package com.more_recipes.even_more_recipes.network.dispatch;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server packets of the Dispatch Core. Handlers run on the server thread (NeoForge's default). */
public final class DispatchCorePackets {

    private DispatchCorePackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Configure.TYPE, Configure.CODEC, DispatchCorePackets::handleConfigure);
    }

    /** The goals screen closed with these goals. */
    public record Configure(BlockPos pos, List<DispatchGoal> goals) implements CustomPacketPayload {
        public static final Type<Configure> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dispatch_core_configure"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Configure> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Configure::pos,
            DispatchGoal.STREAM_CODEC.apply(ByteBufCodecs.list(DispatchGoal.MAX_GOALS)), Configure::goals,
            Configure::new);

        @Override
        public Type<Configure> type() {
            return TYPE;
        }
    }

    private static void handleConfigure(Configure packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        if (!player.level().isLoaded(packet.pos()) || player.distanceToSqr(packet.pos().getCenter()) > 8 * 8 + 16)
            return;
        if (player.level().getBlockEntity(packet.pos()) instanceof DispatchCoreBlockEntity core)
            core.setGoals(packet.goals());
    }
}
