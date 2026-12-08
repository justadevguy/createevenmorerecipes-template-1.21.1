package com.more_recipes.even_more_recipes.smart_pump;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server packets of the Smart Mechanical Pump. Handlers run on the server thread (NeoForge's default). */
public final class SmartPumpPackets {

    private SmartPumpPackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Configure.TYPE, Configure.CODEC, SmartPumpPackets::handleConfigure);
    }

    /** The settings screen closed with these settings. */
    public record Configure(BlockPos pos, boolean invert, int redstone, int flowLimit, int meterBatch, int demandTarget)
        implements CustomPacketPayload {

        public static final Type<Configure> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "smart_pump_configure"));
        public static final StreamCodec<FriendlyByteBuf, Configure> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Configure::pos,
            ByteBufCodecs.BOOL, Configure::invert,
            ByteBufCodecs.VAR_INT, Configure::redstone,
            ByteBufCodecs.VAR_INT, Configure::flowLimit,
            ByteBufCodecs.VAR_INT, Configure::meterBatch,
            ByteBufCodecs.VAR_INT, Configure::demandTarget,
            Configure::new);

        @Override
        public Type<Configure> type() {
            return TYPE;
        }
    }

    private static void handleConfigure(Configure packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        BlockPos pos = packet.pos();
        if (!player.level().isLoaded(pos) || player.distanceToSqr(pos.getCenter()) > 8 * 8 + 16) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.smart_pump.error.too_far"), true);
            return;
        }
        if (!(player.level().getBlockEntity(pos) instanceof SmartPumpBlockEntity pump))
            return;
        if (packet.redstone() < 0 || packet.redstone() >= RedstoneMode.values().length
            || packet.flowLimit() < 1 || packet.flowLimit() > pump.maxRate()
            || packet.meterBatch() < 1 || packet.meterBatch() > SmartPumpBlockEntity.MAX_METER_BATCH
            || packet.demandTarget() < 1 || packet.demandTarget() > SmartPumpBlockEntity.MAX_DEMAND_TARGET) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.smart_pump.error.range"), true);
            return;
        }
        pump.applySettings(packet.invert(), RedstoneMode.byOrdinal(packet.redstone()), packet.flowLimit(),
            packet.meterBatch(), packet.demandTarget());
    }
}
