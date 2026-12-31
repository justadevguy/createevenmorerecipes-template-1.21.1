package com.more_recipes.even_more_recipes.logistics2.gateway;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.lang.ref.WeakReference;
import java.util.UUID;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;

/**
 * A stand-in for one link of the other network, put into this network's link list by a {@link NetworkGatewayBlockEntity}.
 * Create's {@code LogisticsManager} asks it like any Stock Link: {@link #getSummary} is the source link's stock cut to
 * the gateway's whitelist (and to the throughput left), {@link #processRequest} forwards the request to the source link,
 * so the source network's own Packager packs it, to the address the order was given.
 * <p>
 * One stand-in per source link (per inventory, as Create groups them) keeps Create's order bookkeeping exact: every
 * package of an order still comes from one packager per link index, which is what a Re-Packager counts on.
 * Stand-ins are never ticked or saved: the gateway keeps them alive in Create's link cache and removes them.
 * A gateway never relays another gateway's stand-ins, so nothing loops and stock is shared one hop only.
 */
public class GatewayLink extends LogisticallyLinkedBehaviour {

    /** Rank for {@code LinkRanking}: after Reserve Links (1), so a network uses its own stock first. */
    public static final int RANK = 2;

    private final NetworkGatewayBlockEntity gateway;
    private final boolean intoHome;
    private WeakReference<LogisticallyLinkedBehaviour> source;

    GatewayLink(NetworkGatewayBlockEntity gateway, UUID network, LogisticallyLinkedBehaviour source, boolean intoHome) {
        super(gateway, false);
        this.gateway = gateway;
        this.intoHome = intoHome;
        this.freqId = network;
        this.source = new WeakReference<>(source);
        this.redstonePower = source.redstonePower;
    }

    void retarget(LogisticallyLinkedBehaviour source) {
        if (this.source.get() != source)
            this.source = new WeakReference<>(source);
        this.redstonePower = source.redstonePower;
    }

    @Nullable
    private LogisticallyLinkedBehaviour source() {
        LogisticallyLinkedBehaviour link = source.get();
        return isValidLink(link) && gateway.isOpen() ? link : null;
    }

    @Override
    public InventorySummary getSummary(@Nullable IdentifiedInventory ignoredHandler) {
        LogisticallyLinkedBehaviour link = source();
        if (link == null)
            return InventorySummary.EMPTY;
        int budget = gateway.budget(intoHome);
        if (budget <= 0)
            return InventorySummary.EMPTY;
        InventorySummary full = link.getSummary(ignoredHandler);
        if (full.isEmpty())
            return InventorySummary.EMPTY;
        InventorySummary shared = new InventorySummary();
        for (BigItemStack entry : full.getStacks())
            if (!FluidStock.is(entry.stack) && gateway.allows(intoHome, entry.stack))
                shared.add(entry.stack, Math.min(entry.count, budget));
        return shared.isEmpty() ? InventorySummary.EMPTY : shared;
    }

    @Override
    public Pair<PackagerBlockEntity, PackagingRequest> processRequest(ItemStack stack, int amount, String address,
                                                                     int linkIndex, MutableBoolean finalLink, int orderId,
                                                                     @Nullable PackageOrderWithCrafts context,
                                                                     @Nullable IdentifiedInventory ignoredHandler) {
        LogisticallyLinkedBehaviour link = source();
        if (link == null || FluidStock.is(stack) || !gateway.allows(intoHome, stack))
            return null;
        int capped = Math.min(amount, gateway.budget(intoHome));
        if (capped <= 0)
            return null;
        Pair<PackagerBlockEntity, PackagingRequest> request = link.processRequest(stack, capped, address, linkIndex,
            finalLink, orderId, context, ignoredHandler);
        if (request != null)
            gateway.spend(intoHome, request.getSecond().getCount());
        return request;
    }
}
