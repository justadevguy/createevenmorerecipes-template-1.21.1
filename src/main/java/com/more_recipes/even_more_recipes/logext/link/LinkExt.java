package com.more_recipes.even_more_recipes.logext.link;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;

/**
 * The extensions on one Stock Link (guide: {@code guide/systems/logistics-extensions.md}). {@code PackagerLinkBlockEntityMixin}
 * routes the link's two jobs through here when at least one extension is attached: what it offers
 * ({@link #filterSummary}) and what it answers a request with ({@link #process}). Without extensions Create's own code runs
 * untouched. Rules when several are attached: filters and address filters add up (any one letting an item through is
 * enough), gates all have to be open, the biggest Reserve and the smallest Quota left count.
 */
public final class LinkExt {

    private final PackagerLinkBlockEntity link;
    private final List<LinkExtPart> extensions = new ArrayList<>();

    public LinkExt(PackagerLinkBlockEntity link) {
        this.link = link;
    }

    public static LinkExt of(PackagerLinkBlockEntity link) {
        return ((LinkExtHolder) link).logext$linkExt();
    }

    public boolean isEmpty() {
        return extensions.isEmpty();
    }

    public List<LinkExtPart> extensions() {
        return extensions;
    }

    public void add(LinkExtPart extension) {
        if (!extensions.contains(extension))
            extensions.add(extension);
    }

    public void remove(LinkExtPart extension) {
        extensions.remove(extension);
    }

    /** Whether any gate is shut: the link then neither offers nor sends anything. */
    public boolean closed() {
        for (LinkExtPart e : extensions)
            if (e.closes())
                return true;
        return false;
    }

    /** The item filters: an item has to pass one of them (no filter, or an empty one, passes everything). */
    public boolean accepts(ItemStack stack) {
        boolean any = false;
        for (LinkExtPart e : extensions) {
            if (!e.isItemFilter())
                continue;
            any = true;
            if (e.filterAccepts(stack))
                return true;
        }
        return !any;
    }

    /** The address filters: the order's address has to pass one of them. */
    public boolean addressAllows(String address) {
        boolean any = false;
        for (LinkExtPart e : extensions) {
            if (!e.isAddressFilter())
                continue;
            any = true;
            if (e.addressAllows(address))
                return true;
        }
        return !any;
    }

    public int reserve() {
        int best = 0;
        for (LinkExtPart e : extensions)
            best = Math.max(best, e.reserve());
        return best;
    }

    /** Items the quotas still allow in this minute ({@link Integer#MAX_VALUE} without a quota). */
    public int quotaLeft() {
        int left = Integer.MAX_VALUE;
        for (LinkExtPart e : extensions)
            left = Math.min(left, e.quotaLeft());
        return left;
    }

    /** What the link may hand out of {@code count} in stock: minus the reserve, capped by the quotas. */
    public int available(int count) {
        return Math.max(0, Math.min(count - reserve(), quotaLeft()));
    }

    /** What the link offers: the packager's summary through the gate, filters, reserve and quota. */
    public InventorySummary filterSummary(InventorySummary summary) {
        if (summary == InventorySummary.EMPTY || summary.isEmpty() || extensions.isEmpty())
            return summary;
        if (closed())
            return InventorySummary.EMPTY;
        InventorySummary out = new InventorySummary();
        for (BigItemStack entry : summary.getStacks()) {
            if (!accepts(entry.stack))
                continue;
            out.add(entry.stack, available(entry.count));
        }
        return out.isEmpty() ? InventorySummary.EMPTY : out;
    }

    /**
     * Create's {@code PackagerLinkBlockEntity.processRequest} with the extensions in it; null = this link does not answer.
     * The amount sent is counted by every extension that keeps score (Quota, Ledger).
     */
    public @Nullable Pair<PackagerBlockEntity, PackagingRequest> process(ItemStack stack, int amount, String address,
                                                                       int linkIndex, MutableBoolean finalLink, int orderId,
                                                                       @Nullable PackageOrderWithCrafts context,
                                                                       @Nullable IdentifiedInventory ignoredHandler) {
        if (closed() || !accepts(stack) || !addressAllows(address == null ? "" : address))
            return null;
        PackagerBlockEntity packager = link.getPackager();
        if (packager == null || packager.isTargetingSameInventory(ignoredHandler))
            return null;
        int inStock = packager.getAvailableItems().getCountOf(stack);
        int toWithdraw = Math.min(amount, available(inStock));
        if (toWithdraw <= 0)
            return null;
        for (LinkExtPart e : extensions)
            e.sent(stack, toWithdraw);
        return Pair.of(packager, PackagingRequest.create(stack, toWithdraw, address, linkIndex, finalLink, 0, orderId, context));
    }
}
