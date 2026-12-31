package com.more_recipes.even_more_recipes.logistics_node;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.routing.RoutePackets;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → server packets of the Logistics Node and Filter. Handlers run on the server thread (NeoForge's default). */
public final class LogisticsNodePackets {

    private LogisticsNodePackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Use.TYPE, Use.CODEC, LogisticsNodePackets::handleUse);
        registrar.playToServer(Configure.TYPE, Configure.CODEC, LogisticsNodePackets::handleConfigure);
        // The Routed machines' lane screens are the same screen.
        RoutePackets.register(registrar);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /**
     * The player clicked the chain of {@code lift}'s link {@code connection} holding a Logistics Node: place one there
     * (then open its screen), open the existing one's screen, or (sneaking) take the existing one back.
     */
    public record Use(BlockPos lift, BlockPos connection) implements CustomPacketPayload {
        public static final Type<Use> TYPE = new Type<>(id("logistics_node_use"));
        public static final StreamCodec<FriendlyByteBuf, Use> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Use::lift, BlockPos.STREAM_CODEC, Use::connection, Use::new);

        @Override
        public Type<Use> type() {
            return TYPE;
        }
    }

    /**
     * The screen closed with these settings, for the node on {@code lift}'s link {@code connection}, or (when
     * {@code heldFilter}) for the Logistics Filter in the main hand.
     */
    public record Configure(boolean heldFilter, BlockPos lift, BlockPos connection, AddressFilter filter) implements CustomPacketPayload {
        public static final Type<Configure> TYPE = new Type<>(id("logistics_node_configure"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Configure> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, Configure::heldFilter,
            BlockPos.STREAM_CODEC, Configure::lift,
            BlockPos.STREAM_CODEC, Configure::connection,
            AddressFilter.STREAM_CODEC, Configure::filter,
            Configure::new);

        public static Configure forHeld(AddressFilter filter) {
            return new Configure(true, BlockPos.ZERO, BlockPos.ZERO, filter);
        }

        public static Configure forLink(BlockPos lift, BlockPos connection, AddressFilter filter) {
            return new Configure(false, lift, connection, filter);
        }

        @Override
        public Type<Configure> type() {
            return TYPE;
        }
    }

    /** The conveyor at {@code lift}, if it has the link and the player is close enough to it. */
    private static ChainConveyorBlockEntity reachableLink(ServerPlayer player, BlockPos lift, BlockPos connection) {
        if (!player.level().isLoaded(lift))
            return null;
        if (!(player.level().getBlockEntity(lift) instanceof ChainConveyorBlockEntity be))
            return null;
        if (!be.connections.contains(connection))
            return null;
        if (!LogisticsNodes.inReach(player, lift, connection))
            return null;
        return be;
    }

    private static void handleUse(Use packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        ChainConveyorBlockEntity be = reachableLink(player, packet.lift(), packet.connection());
        if (be == null)
            return;
        ItemStack held = player.getMainHandItem();
        if (!LogisticsNodes.isNode(held))
            return;

        AddressFilter existing = LogisticsNodes.get(be, packet.connection());
        if (existing != null) {
            if (player.isShiftKeyDown()) {
                LogisticsNodes.setNode(be, packet.connection(), null);
                ItemStack item = LogisticsNodes.toItem(existing);
                if (!player.getInventory().add(item))
                    player.drop(item, false);
                playSound(player, packet, 0.8f);
                return;
            }
            openScreen(player, packet.lift(), packet.connection(), existing);
            return;
        }

        AddressFilter node = AddressFilter.of(held);
        // A new Smart, Switch or Balancer node starts in block mode with nothing blocked, so it passes everything until
        // set up (it is often placed only for its route cost, contents rule or redstone).
        if (held.is(LogisticsNodes.SMART_ITEM.get()))
            node = node.withSmart(true).orPassAll();
        else if (held.is(LogisticsNodes.SWITCH_ITEM.get()))
            node = node.withRole(AddressFilter.Role.SWITCH, node.invert()).orPassAll();
        else if (held.is(LogisticsNodes.BALANCER_ITEM.get()))
            node = node.withRole(AddressFilter.Role.BALANCER, false).orPassAll();
        LogisticsNodes.setNode(be, packet.connection(), node);
        if (!player.getAbilities().instabuild)
            held.shrink(1);
        playSound(player, packet, 1.2f);
        openScreen(player, packet.lift(), packet.connection(), node);
    }

    private static void playSound(ServerPlayer player, Use packet, float pitch) {
        Vec3 pos = LogisticsNodes.linkCenter(packet.lift(), packet.connection());
        player.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1f, pitch);
    }

    private static void openScreen(ServerPlayer player, BlockPos lift, BlockPos connection, AddressFilter node) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new LogisticsNodeMenu(id, inventory, lift, connection, node),
                Component.translatable(switch (node.role()) {
                    case SWITCH -> "item.createevenmorerecipes.switch_logistics_node";
                    case BALANCER -> "item.createevenmorerecipes.balancer_node";
                    default -> node.smart() ? "item.createevenmorerecipes.smart_logistics_node"
                        : "item.createevenmorerecipes.logistics_node";
                })),
            buf -> LogisticsNodeMenu.writeLinkData(buf, lift, connection, node));
    }

    private static void handleConfigure(Configure packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        if (packet.heldFilter()) {
            ItemStack held = player.getMainHandItem();
            if (held.is(LogisticsNodes.FILTER.get()))
                packet.filter().applyTo(held);
            return;
        }
        ChainConveyorBlockEntity be = reachableLink(player, packet.lift(), packet.connection());
        if (be == null || LogisticsNodes.get(be, packet.connection()) == null)
            return;
        // The node's kind stays what was placed; only its settings change.
        AddressFilter existing = LogisticsNodes.get(be, packet.connection());
        LogisticsNodes.setNode(be, packet.connection(),
            packet.filter().withSmart(existing.smart()).withRole(existing.role(), packet.filter().invert()));
    }
}
