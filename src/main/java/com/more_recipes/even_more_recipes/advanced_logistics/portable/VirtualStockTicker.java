package com.more_recipes.even_more_recipes.advanced_logistics.portable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A Stock Ticker block entity that is never placed: it stands in for a ticker while a Portable Stock Ticker's
 * request screen is open. It sits at {@link PortableStockTicker#VIRTUAL_POS} (below the world, so packets that
 * Create addresses to it are ignored unless {@code BlockEntityConfigurationPacketMixin} routes them here) and is
 * never ticked or initialised on the server, so it never joins the network as a link. Stock summaries and orders go
 * through Create's own code, which only needs the network id.
 */
public class VirtualStockTicker extends StockTickerBlockEntity {

    /** The player using it (server side); the menu stays open while they hold a matching Portable Stock Ticker. */
    private final UUID user;
    private final UUID network;

    public VirtualStockTicker(Level level, UUID network, UUID user) {
        super(AllBlockEntityTypes.STOCK_TICKER.get(), PortableStockTicker.VIRTUAL_POS,
            AllBlocks.STOCK_TICKER.get().defaultBlockState());
        this.user = user;
        this.network = network;
        setLevel(level);
        behaviour.freqId = network;
    }

    public UUID network() {
        return network;
    }

    public String address() {
        return previouslyUsedAddress;
    }

    /** Loads what the item keeps: the categories copied from a ticker and the last address used. */
    public void load(CompoundTag data, HolderLookup.Provider registries) {
        previouslyUsedAddress = data.getString("PreviousAddress");
        categories = new ArrayList<>();
        ListTag list = data.getList("Categories", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++)
            categories.add(ItemStack.parseOptional(registries, list.getCompound(i)));
        if (data.contains("ActiveLinks"))
            activeLinks = data.getInt("ActiveLinks");
    }

    /** What the client copy needs: categories, address and how many links the network has. */
    public CompoundTag clientData(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("PreviousAddress", previouslyUsedAddress == null ? "" : previouslyUsedAddress);
        tag.put("Categories", writeCategories(categories, registries));
        // getRecentSummary also refreshes activeLinks.
        getRecentSummary();
        tag.putInt("ActiveLinks", activeLinks);
        return tag;
    }

    public static ListTag writeCategories(List<ItemStack> categories, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack stack : categories)
            list.add(stack.saveOptional(registries));
        return list;
    }

    /** The categories of a real ticker, read through its saved data (its field isn't reachable from here). */
    public static ListTag categoriesOf(StockTickerBlockEntity ticker, HolderLookup.Provider registries) {
        return ticker.saveWithoutMetadata(registries).getList("Categories", Tag.TAG_COMPOUND);
    }

    /** Client: Create's screen refreshes its stock when this counter passes 15; a placed ticker counts it in tick(). */
    public void clientTick() {
        if (ticksSinceLastUpdate < 100)
            ticksSinceLastUpdate++;
    }

    @Override
    public boolean canPlayerUse(Player player) {
        return player.getUUID().equals(user) && PortableStockTicker.holding(player, network) != null;
    }

    // Never placed: nothing to sync or save, and Create's chunk updates would index a section below the world.
    @Override
    public void sendData() {}

    @Override
    public void notifyUpdate() {}

    @Override
    public void setChanged() {}

    @Override
    public void tick() {}
}
