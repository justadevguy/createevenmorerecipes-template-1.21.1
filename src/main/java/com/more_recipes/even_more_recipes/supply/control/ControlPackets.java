package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.more_recipes.even_more_recipes.network.monitor.NetworkMonitorBlockEntity;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * The Control Centre's screens: snapshots to the client, button presses to the server. A press is for the block at its
 * position, or for the held Network Remote when {@code remote}; the server checks reach and the network's lock.
 */
public final class ControlPackets {

    public static final int LISTED = 400;
    private static final double REACH_SQR = 12 * 12;

    public static final int REFRESH = 0;
    public static final int RESERVE = 1;
    public static final int ORDER = 2;
    public static final int WATCH = 3;
    public static final int ADJUST_FIRST = 4;
    public static final int ADJUST_SECOND = 5;
    public static final int REMOVE_ROW = 6;
    public static final int INTERVAL = 7;
    public static final int ADDRESS = 8;
    public static final int SEND = 9;

    private ControlPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(OpenStock.TYPE, OpenStock.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.supply.client.StockScreen.open(packet.data())));
        registrar.playToClient(OpenRules.TYPE, OpenRules.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.supply.client.RulesScreen.open(packet.data())));
        registrar.playToServer(Press.TYPE, Press.CODEC, ControlPackets::press);
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    public record OpenStock(CompoundTag data) implements CustomPacketPayload {
        public static final Type<OpenStock> TYPE = ControlPackets.type("control_stock");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenStock> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, OpenStock::data, OpenStock::new);

        @Override
        public Type<OpenStock> type() {
            return TYPE;
        }
    }

    public record OpenRules(CompoundTag data) implements CustomPacketPayload {
        public static final Type<OpenRules> TYPE = ControlPackets.type("control_rules");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenRules> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, OpenRules::data, OpenRules::new);

        @Override
        public Type<OpenRules> type() {
            return TYPE;
        }
    }

    public record Press(BlockPos pos, boolean remote, int action, int value, ItemStack stack, String text)
        implements CustomPacketPayload {
        public static final Type<Press> TYPE = ControlPackets.type("control_press");
        public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Press::pos, ByteBufCodecs.BOOL, Press::remote, ByteBufCodecs.VAR_INT, Press::action,
            ByteBufCodecs.INT, Press::value, ItemStack.OPTIONAL_STREAM_CODEC, Press::stack,
            ByteBufCodecs.stringUtf8(64), Press::text, Press::new);

        @Override
        public Type<Press> type() {
            return TYPE;
        }
    }

    /** Create's network lock, with a message when it refuses. */
    public static boolean mayUse(Player player, UUID network) {
        if (Create.LOGISTICS.mayInteract(network, player))
            return true;
        player.displayClientMessage(Component.translatable("createevenmorerecipes.control.locked"), true);
        return false;
    }

    /** The stock screen: of a Network Monitor, or of the Network Remote's network when {@code monitor} is null. */
    public static void openStock(ServerPlayer player, UUID network, NetworkMonitorBlockEntity monitor) {
        HolderLookup.Provider registries = player.registryAccess();
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        List<BigItemStack> stock = new ArrayList<>(summary.getStacks());
        stock.removeIf(entry -> entry.count <= 0);
        stock.sort(Comparator.comparingInt((BigItemStack entry) -> Reservations.reserved(network, entry.stack) > 0 ? 0 : 1)
            .thenComparing(Comparator.comparingInt((BigItemStack entry) -> entry.count).reversed()));
        ListTag list = new ListTag();
        for (BigItemStack entry : stock.subList(0, Math.min(LISTED, stock.size()))) {
            CompoundTag row = StackRows.row(entry.stack, entry.count, registries);
            row.putInt("Reserved", Reservations.reserved(network, entry.stack));
            list.add(row);
        }
        for (BigItemStack held : Reservations.of(network)) {
            if (summary.getCountOf(held.stack) > 0)
                continue;
            CompoundTag row = StackRows.row(held.stack, 0, registries);
            row.putInt("Reserved", held.count);
            list.add(row);
        }
        CompoundTag data = new CompoundTag();
        data.put("Stock", list);
        data.putBoolean("Remote", monitor == null);
        if (monitor != null) {
            data.putLong("Pos", monitor.getBlockPos().asLong());
            monitor.history(data);
        }
        PacketDistributor.sendToPlayer(player, new OpenStock(data));
    }

    public static void openRules(ServerPlayer player, RulesBlockEntity be) {
        CompoundTag data = new CompoundTag();
        data.putLong("Pos", be.getBlockPos().asLong());
        data.putBoolean("Scheduler", be instanceof SchedulerBlockEntity);
        be.screenData(data);
        PacketDistributor.sendToPlayer(player, new OpenRules(data));
    }

    private static void press(Press packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player))
                return;
            if (packet.remote()) {
                for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack held = player.getItemInHand(hand);
                    UUID network = held.getItem() instanceof NetworkRemoteItem ? NetworkRemoteItem.network(held) : null;
                    if (network != null && mayUse(player, network)) {
                        stockPress(player, network, null, packet);
                        return;
                    }
                }
                return;
            }
            if (!player.serverLevel().isLoaded(packet.pos())
                || SableCompat.distanceSqr(player.level(), player.position(), Vec3.atCenterOf(packet.pos())) > REACH_SQR)
                return;
            var be = player.level().getBlockEntity(packet.pos());
            if (be instanceof NetworkMonitorBlockEntity monitor && mayUse(player, monitor.network()))
                stockPress(player, monitor.network(), monitor, packet);
            else if (be instanceof RulesBlockEntity rules && mayUse(player, rules.network()))
                rulesPress(player, rules, packet);
        });
    }

    private static void stockPress(ServerPlayer player, UUID network, NetworkMonitorBlockEntity monitor, Press packet) {
        ItemStack stack = packet.stack();
        int max = FluidStock.is(stack) ? RulesBlockEntity.MAX_MB : RulesBlockEntity.MAX_ITEMS;
        int value = Math.max(0, Math.min(max, packet.value()));
        switch (packet.action()) {
            case RESERVE -> Reservations.set(network, stack, value);
            case ORDER -> {
                if (stack.isEmpty() || value == 0 || packet.text().isBlank())
                    return;
                OrderSlips.Result result = OrderSlips.send(network, new OrderSlipData(PackageOrderWithCrafts.simple(
                    List.of(new BigItemStack(stack.copyWithCount(1), value))), packet.text().trim()), true,
                    RequestType.PLAYER);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.order_scheduler.status."
                    + result.name().toLowerCase(java.util.Locale.ROOT)), true);
            }
            case WATCH -> {
                if (monitor != null)
                    monitor.watch(stack);
            }
            default -> {
            }
        }
        openStock(player, network, monitor);
    }

    private static void rulesPress(ServerPlayer player, RulesBlockEntity rules, Press packet) {
        // For row buttons the value packs the row (low byte) and the change (the rest).
        int row = packet.value() & 0xFF;
        int delta = packet.value() >> 8;
        switch (packet.action()) {
            case ADJUST_FIRST -> rules.adjust(row, false, delta);
            case ADJUST_SECOND -> rules.adjust(row, true, delta);
            case REMOVE_ROW -> rules.removeRow(row);
            default -> {
                if (rules instanceof SchedulerBlockEntity scheduler) {
                    if (packet.action() == INTERVAL)
                        scheduler.setInterval(packet.value());
                    else if (packet.action() == ADDRESS)
                        scheduler.setAddress(packet.text().trim());
                    else if (packet.action() == SEND)
                        scheduler.send();
                }
            }
        }
        openRules(player, rules);
    }
}
