package com.more_recipes.even_more_recipes.advanced_logistics.portable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryHidingPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperLockPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Portable Stock Ticker: a handheld item tuned to a logistics network that opens Create's own stock request screen
 * anywhere, in any dimension. Create's stock summaries and orders only need the network id, so the screen is
 * driven by a {@link VirtualStockTicker} that is never placed:
 * <ul>
 *   <li>Server: {@link #open} makes the virtual ticker, keeps it in {@link #SESSIONS} and opens Create's menu for it
 *   at {@link #VIRTUAL_POS}. The screen's packets name that position; {@code BlockEntityConfigurationPacketMixin}
 *   hands the whitelisted ones ({@link #isSessionPacket}) to the session's ticker, then {@link #persist} saves the
 *   address to the item. Sessions outlive the menu, because the screen sends its last packets after closing.</li>
 *   <li>Client: {@code StockKeeperRequestMenuMixin} and {@code LogisticalStockResponsePacketMixin} resolve
 *   {@link #VIRTUAL_POS} to a client copy built from the menu data; {@code StockKeeperRequestScreenMixin} ticks it
 *   and stops Create's screen closing for lack of a seated stock keeper.</li>
 * </ul>
 * Limits: categories are copied from a Stock Ticker when tuning (re-tune to refresh); there is no keeper portrait;
 * shops and payments don't apply.
 */
public final class PortableStockTicker {

    /** Below the world, so Create's own packet handling (which checks the position is loaded) ignores it. */
    public static final BlockPos VIRTUAL_POS = new BlockPos(0, -2000, 0);

    public static final Map<UUID, VirtualStockTicker> SESSIONS = new ConcurrentHashMap<>();

    /** The item's data: Network (UUID), PreviousAddress, Categories. */
    public static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(AdvancedLogistics.PORTABLE_TICKER_DATA.get(), CustomData.EMPTY).copyTag();
    }

    @Nullable
    public static UUID network(ItemStack stack) {
        CompoundTag data = data(stack);
        return data.hasUUID("Network") ? data.getUUID("Network") : null;
    }

    /** A Portable Stock Ticker tuned to this network in either hand, or null. */
    @Nullable
    public static ItemStack holding(Player player, UUID network) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(AdvancedLogistics.PORTABLE_STOCK_TICKER.get()) && network.equals(network(stack)))
                return stack;
        }
        return null;
    }

    /** Opens Create's request screen for the item's network. */
    public static void open(ServerPlayer player, ItemStack stack) {
        UUID network = network(stack);
        if (network == null) {
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.portable_stock_ticker.not_linked")
                .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!Create.LOGISTICS.mayInteract(network, player)) {
            player.displayClientMessage(Component.translatable("create.stock_keeper.locked").withStyle(ChatFormatting.RED), true);
            return;
        }

        VirtualStockTicker ticker = new VirtualStockTicker(player.level(), network, player.getUUID());
        ticker.load(data(stack), player.registryAccess());
        SESSIONS.put(player.getUUID(), ticker);

        boolean showLock = Create.LOGISTICS.mayAdministrate(network, player) && Create.LOGISTICS.isLockable(network);
        boolean locked = Create.LOGISTICS.isLocked(network);
        CompoundTag clientData = ticker.clientData(player.registryAccess());
        clientData.putUUID("Network", network);
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> StockKeeperRequestMenu.create(id, inv, ticker), Component.empty()),
            buf -> {
                // Create's menu data, then ours (read by StockKeeperRequestMenuMixin).
                buf.writeBoolean(showLock);
                buf.writeBoolean(locked);
                buf.writeBlockPos(VIRTUAL_POS);
                buf.writeNbt(clientData);
            });
        ticker.getRecentSummary().divideAndSendTo(player, VIRTUAL_POS);
    }

    /** The screen's packets that make sense for a virtual ticker. */
    public static boolean isSessionPacket(Object packet) {
        return packet instanceof LogisticalStockRequestPacket || packet instanceof PackageOrderRequestPacket
            || packet instanceof StockKeeperLockPacket || packet instanceof StockKeeperCategoryHidingPacket;
    }

    /** The player's session ticker, if they still hold its item. */
    @Nullable
    public static VirtualStockTicker session(ServerPlayer player) {
        VirtualStockTicker ticker = SESSIONS.get(player.getUUID());
        if (ticker == null || ticker.getLevel() != player.level() || holding(player, ticker.network()) == null)
            return null;
        return ticker;
    }

    /** Saves the address last ordered to back onto the item. */
    public static void persist(ServerPlayer player, VirtualStockTicker ticker) {
        ItemStack stack = holding(player, ticker.network());
        if (stack == null)
            return;
        CompoundTag data = data(stack);
        String address = ticker.address() == null ? "" : ticker.address();
        if (address.equals(data.getString("PreviousAddress")))
            return;
        data.putString("PreviousAddress", address);
        stack.set(AdvancedLogistics.PORTABLE_TICKER_DATA.get(), CustomData.of(data));
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SESSIONS.remove(event.getEntity().getUUID());
    }

    private PortableStockTicker() {}
}
