package com.more_recipes.even_more_recipes.supply.contracts;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/** The Freight Office screen: a snapshot to the client, button presses back (checked for reach). */
public final class ContractPackets {

    public static final int TAKE = 0;
    public static final int DROP = 1;
    public static final int BUY = 2;
    public static final int REROLL = 3;
    public static final int REROLL_COST = 2;

    private static final double REACH_SQR = 12 * 12;

    private ContractPackets() {}

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(Open.TYPE, Open.CODEC, (packet, context) -> context.enqueueWork(
            () -> com.more_recipes.even_more_recipes.supply.client.ContractScreen.open(packet.data())));
        registrar.playToServer(Press.TYPE, Press.CODEC, ContractPackets::press);
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    public record Open(CompoundTag data) implements CustomPacketPayload {
        public static final Type<Open> TYPE = ContractPackets.type("contract_office");
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(
            ByteBufCodecs.TRUSTED_COMPOUND_TAG, Open::data, Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    public record Press(BlockPos pos, int action, String id) implements CustomPacketPayload {
        public static final Type<Press> TYPE = ContractPackets.type("contract_press");
        public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, Press::pos, ByteBufCodecs.VAR_INT, Press::action,
            ByteBufCodecs.stringUtf8(128), Press::id, Press::new);

        @Override
        public Type<Press> type() {
            return TYPE;
        }
    }

    public static int vouchers(ServerPlayer player) {
        return player.getInventory().items.stream().filter(s -> s.is(Contracts.VOUCHER.get()))
            .mapToInt(ItemStack::getCount).sum();
    }

    private static boolean pay(ServerPlayer player, int cost) {
        if (vouchers(player) < cost)
            return false;
        for (ItemStack stack : player.getInventory().items) {
            if (cost <= 0)
                break;
            if (stack.is(Contracts.VOUCHER.get())) {
                int taken = Math.min(cost, stack.getCount());
                stack.shrink(taken);
                cost -= taken;
            }
        }
        return true;
    }

    private static int office(ServerPlayer player, BlockPos pos) {
        return player.level().getBlockState(pos).getBlock() instanceof FreightOfficeBlock block ? block.tier : 0;
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        ContractLedger ledger = ContractLedger.get(player.server);
        ContractLedger.Account account = ledger.account(player.getUUID());
        long now = player.server.overworld().getGameTime();
        ledger.name(player.getUUID(), player.getGameProfile().getName());
        int office = office(player, pos);
        ledger.refresh(account, now, player.getRandom(), false, ContractLedger.OFFERS + 2 * office);
        var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);

        CompoundTag data = new CompoundTag();
        data.putLong("Pos", pos.asLong());
        data.putInt("Level", account.level());
        data.putInt("Reputation", account.reputation);
        data.putInt("Next", account.level() < ContractLedger.LEVELS.length ? ContractLedger.LEVELS[account.level()] : -1);
        data.putInt("Max", account.maxActive() + office);
        data.putInt("Vouchers", vouchers(player));
        data.putInt("Refresh", (int) Math.max(0, (account.offersUntil - now) / 20));

        ListTag offers = new ListTag();
        for (ResourceLocation id : account.offers) {
            ContractDefs.Contract c = ContractDefs.contracts().get(id);
            if (c == null)
                continue;
            ContractRef shown = new ContractRef(player.getUUID(), player.getUUID(), id, c.lines(), ContractLedger.bonus(c.vouchers(), office),
                c.reputation(), false, c.terms(0));
            ContractRef.CODEC.encodeStart(ops, shown).result().ifPresent(offers::add);
        }
        data.put("Offers", offers);
        ListTag active = new ListTag();
        account.active.values().forEach(ref -> ContractRef.CODEC.encodeStart(ops, ref).result()
            .ifPresent(active::add));
        data.put("Active", active);

        ListTag exchange = new ListTag();
        ContractDefs.exchange().forEach((id, offer) -> {
            CompoundTag row = new CompoundTag();
            row.putString("Id", id.toString());
            row.put("Item", offer.result().save(player.registryAccess()));
            row.putInt("Cost", offer.cost());
            row.putInt("Level", offer.level());
            exchange.add(row);
        });
        data.put("Exchange", exchange);
        PacketDistributor.sendToPlayer(player, new Open(data));
    }

    private static void press(Press packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                || !player.serverLevel().isLoaded(packet.pos())
                || SableCompat.distanceSqr(player.level(), player.position(), Vec3.atCenterOf(packet.pos())) > REACH_SQR
                || !(player.level().getBlockState(packet.pos()).getBlock() instanceof FreightOfficeBlock block))
                return;
            ContractLedger ledger = ContractLedger.get(player.server);
            ContractLedger.Account account = ledger.account(player.getUUID());
            switch (packet.action()) {
                case TAKE -> {
                    ResourceLocation id = ResourceLocation.tryParse(packet.id());
                    ContractRef ref = id == null ? null : ledger.take(player.getUUID(), id,
                        player.server.overworld().getGameTime(), block.tier);
                    if (ref != null) {
                        ledger.name(player.getUUID(), player.getGameProfile().getName());
                        ItemHandlerHelper.giveItemToPlayer(player, ContractClipboardItem.of(ref));
                        if (ref.terms().courier() > 0)
                            ItemHandlerHelper.giveItemToPlayer(player, SealedCrateItem.of(ref, player));
                    } else
                        player.displayClientMessage(
                            Component.translatable("createevenmorerecipes.contract.full"), true);
                }
                case DROP -> {
                    try {
                        ledger.drop(player.getUUID(), UUID.fromString(packet.id()));
                    } catch (IllegalArgumentException ignored) {
                        return;
                    }
                }
                case BUY -> {
                    ResourceLocation id = ResourceLocation.tryParse(packet.id());
                    ContractDefs.Exchange offer = id == null ? null : ContractDefs.exchange().get(id);
                    if (offer == null || offer.level() > account.level())
                        return;
                    if (pay(player, offer.cost()))
                        ItemHandlerHelper.giveItemToPlayer(player, offer.result());
                    else
                        player.displayClientMessage(
                            Component.translatable("createevenmorerecipes.contract.poor"), true);
                }
                case REROLL -> {
                    if (pay(player, REROLL_COST))
                        ledger.refresh(account, player.server.overworld().getGameTime(), player.getRandom(), true,
                            ContractLedger.OFFERS + 2 * block.tier);
                    else
                        player.displayClientMessage(
                            Component.translatable("createevenmorerecipes.contract.poor"), true);
                }
                default -> {
                    return;
                }
            }
            open(player, packet.pos());
        });
    }
}
