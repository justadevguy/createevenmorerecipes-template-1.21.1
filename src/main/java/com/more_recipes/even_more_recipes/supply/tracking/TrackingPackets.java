package com.more_recipes.even_more_recipes.supply.tracking;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.supply.SupplyChain;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** The Tracking Tablet's packets: screen snapshots to the client, rule and queue changes to the server. */
public final class TrackingPackets {

    public static final int LISTED = 60;
    /** How far (squared) a player may be from a packager whose queue they change. */
    private static final double REACH_SQR = 12 * 12;

    public static final int UP = 0;
    public static final int DOWN = 1;
    public static final int PRIORITY = 2;
    public static final int RELEASE = 3;

    private TrackingPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(OpenTracking.TYPE, OpenTracking.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.supply.client.TrackingScreen.open(packet.data())));
        registrar.playToClient(OpenQueue.TYPE, OpenQueue.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.supply.client.QueueScreen.open(packet.data())));
        registrar.playToServer(SetRule.TYPE, SetRule.CODEC, TrackingPackets::setRule);
        registrar.playToServer(QueueAction.TYPE, QueueAction.CODEC, TrackingPackets::queueAction);
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    public record OpenTracking(CompoundTag data) implements CustomPacketPayload {
        public static final Type<OpenTracking> TYPE = TrackingPackets.type("tracking_open");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenTracking> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, OpenTracking::data, OpenTracking::new);

        @Override
        public Type<OpenTracking> type() {
            return TYPE;
        }
    }

    public record OpenQueue(CompoundTag data) implements CustomPacketPayload {
        public static final Type<OpenQueue> TYPE = TrackingPackets.type("tracking_queue");
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenQueue> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, OpenQueue::data, OpenQueue::new);

        @Override
        public Type<OpenQueue> type() {
            return TYPE;
        }
    }

    public record SetRule(String pattern, int level) implements CustomPacketPayload {
        public static final Type<SetRule> TYPE = TrackingPackets.type("tracking_rule");
        public static final StreamCodec<RegistryFriendlyByteBuf, SetRule> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), SetRule::pattern, ByteBufCodecs.VAR_INT, SetRule::level, SetRule::new);

        @Override
        public Type<SetRule> type() {
            return TYPE;
        }
    }

    public record QueueAction(BlockPos pos, int index, int number, int action) implements CustomPacketPayload {
        public static final Type<QueueAction> TYPE = TrackingPackets.type("tracking_queue_action");
        public static final StreamCodec<RegistryFriendlyByteBuf, QueueAction> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, QueueAction::pos, ByteBufCodecs.VAR_INT, QueueAction::index,
            ByteBufCodecs.VAR_INT, QueueAction::number, ByteBufCodecs.VAR_INT, QueueAction::action, QueueAction::new);

        @Override
        public Type<QueueAction> type() {
            return TYPE;
        }
    }

    private static boolean holdsTablet(ServerPlayer player) {
        for (InteractionHand hand : InteractionHand.values())
            if (player.getItemInHand(hand).getItem() instanceof TrackingTabletItem)
                return true;
        return false;
    }

    public static void sendTracking(ServerPlayer player, int selected) {
        PackageLedger ledger = PackageLedger.get(player.server);
        CompoundTag data = new CompoundTag();
        data.putLong("Now", player.server.overworld().getGameTime());
        data.putInt("Selected", selected);
        List<PackageLedger.Shipment> recent = ledger.recent(LISTED);
        PackageLedger.Shipment wanted = ledger.shipment(selected);
        ListTag list = new ListTag();
        if (wanted != null && !recent.contains(wanted))
            list.add(wanted.save());
        recent.forEach(s -> list.add(s.save()));
        data.put("Shipments", list);
        ListTag rules = new ListTag();
        for (PackageLedger.Rule rule : ledger.rules()) {
            CompoundTag row = new CompoundTag();
            row.putString("Pattern", rule.pattern());
            row.putInt("Level", rule.level());
            rules.add(row);
        }
        data.put("Rules", rules);
        PacketDistributor.sendToPlayer(player, new OpenTracking(data));
    }

    public static void sendQueue(ServerPlayer player, PackagerBlockEntity packager) {
        CompoundTag data = new CompoundTag();
        data.putLong("Pos", packager.getBlockPos().asLong());
        ListTag list = new ListTag();
        int index = 0;
        for (BigItemStack entry : packager.queuedExitingPackages) {
            PackageLedger.Shipment view = PackageLedger.get(player.server).shipment(Tracking.numberOf(entry.stack));
            CompoundTag row = new CompoundTag();
            row.putInt("Index", index++);
            row.putInt("Number", Tracking.numberOf(entry.stack));
            row.putInt("Priority", Tracking.priorityOf(entry.stack));
            row.putString("Address", PackageItem.getAddress(entry.stack));
            row.putInt("Count", entry.count);
            if (view != null)
                row.putInt("Total", view.total);
            list.add(row);
        }
        data.put("Queue", list);
        PacketDistributor.sendToPlayer(player, new OpenQueue(data));
    }

    private static void setRule(SetRule packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && holdsTablet(player)) {
                PackageLedger.get(player.server).setRule(packet.pattern().trim(), packet.level());
                sendTracking(player, 0);
            }
        });
    }

    private static void queueAction(QueueAction packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !holdsTablet(player)
                || !player.serverLevel().isLoaded(packet.pos())
                || SableCompat.distanceSqr(player.level(), player.position(), Vec3.atCenterOf(packet.pos())) > REACH_SQR
                || !(player.level().getBlockEntity(packet.pos()) instanceof PackagerBlockEntity packager))
                return;
            apply(player, packager, packet);
            sendQueue(player, packager);
        });
    }

    private static void apply(ServerPlayer player, PackagerBlockEntity packager, QueueAction packet) {
        List<BigItemStack> queue = packager.queuedExitingPackages;
        int i = packet.index();
        // The queue moves while the screen is open: act only when the row still holds the same package.
        if (i < 0 || i >= queue.size() || Tracking.numberOf(queue.get(i).stack) != packet.number())
            return;
        BigItemStack entry = queue.get(i);
        switch (packet.action()) {
            case UP -> {
                if (i > 0)
                    queue.add(i - 1, queue.remove(i));
            }
            case DOWN -> {
                if (i + 1 < queue.size())
                    queue.add(i + 1, queue.remove(i));
            }
            case PRIORITY -> {
                int next = (Tracking.priorityOf(entry.stack) + 1) % 4;
                if (next == 0)
                    entry.stack.remove(SupplyChain.PACKAGE_PRIORITY.get());
                else
                    entry.stack.set(SupplyChain.PACKAGE_PRIORITY.get(), next);
                queue.remove(i);
                Tracking.enqueue(queue, entry);
                PackageLedger ledger = PackageLedger.get(player.server);
                PackageLedger.Shipment shipment = ledger.shipment(Tracking.numberOf(entry.stack));
                if (shipment != null) {
                    shipment.priority = next;
                    ledger.setDirty();
                }
            }
            case RELEASE -> {
                ItemStack box = entry.stack.copyWithCount(1);
                entry.count--;
                if (entry.count <= 0)
                    queue.remove(i);
                Tracking.record(player.level(), box, "released", player.getName().getString(),
                    PackageLedger.Status.RELEASED);
                if (!player.getInventory().add(box))
                    player.drop(box, false);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.tracking.released"), true);
            }
            default -> {
                return;
            }
        }
        packager.setChanged();
        packager.notifyUpdate();
    }
}
