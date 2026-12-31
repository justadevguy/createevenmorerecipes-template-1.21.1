package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → server: the calibration screen's result. */
public final class PanelPackets {

    private static final double REACH_SQR = 10 * 10;

    private PanelPackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Calibrate.TYPE, Calibrate.CODEC, PanelPackets::handle);
    }

    public record Calibrate(BlockPos pos, int slot, boolean unlink, String label, boolean scaled, float min, float max,
                            String unit) implements CustomPacketPayload {
        public static final Type<Calibrate> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "panel_calibrate"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Calibrate> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos);
                buf.writeVarInt(p.slot);
                buf.writeBoolean(p.unlink);
                buf.writeUtf(p.label, Link.MAX_TEXT);
                buf.writeBoolean(p.scaled);
                buf.writeFloat(p.min);
                buf.writeFloat(p.max);
                buf.writeUtf(p.unit, Link.MAX_TEXT);
            },
            buf -> new Calibrate(buf.readBlockPos(), buf.readVarInt(), buf.readBoolean(), buf.readUtf(Link.MAX_TEXT),
                buf.readBoolean(), buf.readFloat(), buf.readFloat(), buf.readUtf(Link.MAX_TEXT)));

        @Override
        public Type<Calibrate> type() {
            return TYPE;
        }
    }

    private static void handle(Calibrate packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player) || !player.level().isLoaded(packet.pos())
            || SableCompat.distanceSqr(player.level(), player.getEyePosition(), Vec3.atCenterOf(packet.pos())) > REACH_SQR
            || !player.isHolding(Panels.CALIBRATION_KEY.get()) || !player.mayBuild()
            || !(player.level().getBlockEntity(packet.pos()) instanceof PanelBlockEntity panel)
            || packet.slot() < 0 || packet.slot() >= panel.slots())
            return;
        Link link = panel.link(packet.slot());
        if (link == null)
            return;
        if (packet.unlink()) {
            panel.setLink(packet.slot(), null);
            return;
        }
        float min = Float.isFinite(packet.min()) ? packet.min() : 0;
        float max = Float.isFinite(packet.max()) ? packet.max() : 100;
        panel.setLink(packet.slot(),
            new Link(link.pos(), packet.label(), packet.scaled(), min, max, packet.unit()));
    }
}
