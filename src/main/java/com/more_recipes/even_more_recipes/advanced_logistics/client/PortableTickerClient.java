package com.more_recipes.even_more_recipes.advanced_logistics.client;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.advanced_logistics.portable.VirtualStockTicker;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;

/** Client side of the Portable Stock Ticker (see PortableStockTicker), used by the client mixins. */
public final class PortableTickerClient {

    /** The client copy of the virtual ticker for the menu Create is building, from the data the server appended. */
    public static VirtualStockTicker ticker(RegistryFriendlyByteBuf buf) {
        CompoundTag data = buf.readNbt();
        Minecraft mc = Minecraft.getInstance();
        UUID network = data != null && data.hasUUID("Network") ? data.getUUID("Network") : new UUID(0, 0);
        VirtualStockTicker ticker = new VirtualStockTicker(mc.level, network, mc.player.getUUID());
        if (data != null)
            ticker.load(data, mc.level.registryAccess());
        return ticker;
    }

    /** The open request screen's virtual ticker, for stock packets addressed to the virtual position. */
    @Nullable
    public static VirtualStockTicker openTicker() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.containerMenu instanceof StockKeeperRequestMenu menu
            && menu.contentHolder instanceof VirtualStockTicker ticker)
            return ticker;
        return null;
    }

    private PortableTickerClient() {}
}
