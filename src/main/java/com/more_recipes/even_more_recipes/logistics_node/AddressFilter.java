package com.more_recipes.even_more_recipes.logistics_node;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.filter.FilterItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.box.PackageItem;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * A list of package address patterns (Create's glob syntax, e.g. {@code Farm*}) that either allows only matching
 * packages or blocks them. Used by Logistics Nodes on chain conveyor links, stored on the Logistics Node and Logistics
 * Filter items (as the {@code createevenmorerecipes:address_filter} data component), and tested by the Logistics
 * Filter in Create's filter slots.
 *
 * @param deny          false: only listed addresses pass. true: listed addresses are blocked, everything else passes.
 * @param addresses     up to {@link #MAX_ADDRESSES} typed entries
 * @param filterAddress the address of the Package Filter put in the ghost slot ("" if none); counts as one more entry
 * @param smart         a Smart Logistics Node (Network tier): the next two settings apply. Never stored on items:
 *                      the item type says it ({@link LogisticsNodes#toItem})
 * @param contents      Smart only: a package passes only if some item in it passes this Create filter (or matches
 *                      this item); empty for no rule
 * @param cost          Smart only: extra hops added to every route advertised across the link, so routes avoid it
 *                      when there is another way ({@link #MAX_COST} at most)
 */
public record AddressFilter(boolean deny, List<String> addresses, String filterAddress, boolean smart, ItemStack contents, int cost) {

    public static final int MAX_ADDRESSES = 8;
    public static final int MAX_ADDRESS_LENGTH = 25;

    public static final int MAX_COST = 16;

    public static final AddressFilter EMPTY = new AddressFilter(false, List.of(), "", false, ItemStack.EMPTY, 0);

    public static final Codec<AddressFilter> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.BOOL.optionalFieldOf("deny", false).forGetter(AddressFilter::deny),
        Codec.STRING.listOf().optionalFieldOf("addresses", List.of()).forGetter(AddressFilter::addresses),
        Codec.STRING.optionalFieldOf("filter", "").forGetter(AddressFilter::filterAddress),
        Codec.BOOL.optionalFieldOf("smart", false).forGetter(AddressFilter::smart),
        ItemStack.OPTIONAL_CODEC.optionalFieldOf("contents", ItemStack.EMPTY).forGetter(AddressFilter::contents),
        Codec.INT.optionalFieldOf("cost", 0).forGetter(AddressFilter::cost)
    ).apply(i, AddressFilter::of));

    public static final StreamCodec<RegistryFriendlyByteBuf, AddressFilter> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, AddressFilter::deny,
        ByteBufCodecs.stringUtf8(MAX_ADDRESS_LENGTH * 4).apply(ByteBufCodecs.list(MAX_ADDRESSES)), AddressFilter::addresses,
        ByteBufCodecs.stringUtf8(MAX_ADDRESS_LENGTH * 4), AddressFilter::filterAddress,
        ByteBufCodecs.BOOL, AddressFilter::smart,
        ItemStack.OPTIONAL_STREAM_CODEC, AddressFilter::contents,
        ByteBufCodecs.VAR_INT, AddressFilter::cost,
        AddressFilter::of);

    /** Trims, de-duplicates and limits the entries, so anything decoded or typed ends up valid. */
    public static AddressFilter of(boolean deny, List<String> addresses, String filterAddress) {
        return of(deny, addresses, filterAddress, false, ItemStack.EMPTY, 0);
    }

    public static AddressFilter of(boolean deny, List<String> addresses, String filterAddress, boolean smart,
                                   ItemStack contents, int cost) {
        List<String> clean = new ArrayList<>();
        for (String a : addresses) {
            String trimmed = clip(a);
            if (trimmed.isEmpty() || clean.contains(trimmed))
                continue;
            clean.add(trimmed);
            if (clean.size() >= MAX_ADDRESSES)
                break;
        }
        return new AddressFilter(deny, List.copyOf(clean), clip(filterAddress), smart,
            contents.isEmpty() ? ItemStack.EMPTY : contents.copyWithCount(1), Math.clamp(cost, 0, MAX_COST));
    }

    public AddressFilter withSmart(boolean smart) {
        return of(deny, addresses, filterAddress, smart, contents, cost);
    }

    /** Records compare ItemStacks by identity; settings compare by value (item components need this). */
    @Override
    public boolean equals(Object o) {
        return o instanceof AddressFilter f && deny == f.deny && smart == f.smart && cost == f.cost
            && addresses.equals(f.addresses) && filterAddress.equals(f.filterAddress)
            && ItemStack.matches(contents, f.contents);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(deny, addresses, filterAddress, smart, cost, ItemStack.hashItemAndComponents(contents));
    }

    private static String clip(String s) {
        String trimmed = s.trim();
        return trimmed.length() > MAX_ADDRESS_LENGTH ? trimmed.substring(0, MAX_ADDRESS_LENGTH) : trimmed;
    }

    public boolean isEmpty() {
        return !deny && addresses.isEmpty() && filterAddress.isEmpty() && contents.isEmpty() && cost == 0;
    }

    /** Whether this package may travel the link: its address, and for a Smart node its contents. */
    public boolean allowsPackage(ItemStack box, @Nullable Level level) {
        if (!allows(PackageItem.getAddress(box)))
            return false;
        if (!smart || contents.isEmpty() || level == null)
            return true;
        FilterItemStack filter = FilterItemStack.of(contents);
        ItemStackHandler items = PackageItem.getContents(box);
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty() && filter.test(level, stack))
                return true;
        }
        return false;
    }

    /** Extra route length across the link (Smart nodes only). */
    public int routeCost() {
        return smart ? cost : 0;
    }

    /** Whether a package with this address passes. */
    public boolean allows(String packageAddress) {
        return listed(packageAddress) != deny;
    }

    /**
     * Whether a route to this frogport address may be advertised past the filter. A catch-all port ("*") matches every
     * pattern, so it only counts as listed when the list itself holds "*".
     */
    public boolean allowsPort(String port) {
        if ("*".equals(port))
            return entries().contains("*") != deny;
        return allows(port);
    }

    private boolean listed(String address) {
        for (String entry : entries())
            if (PackageItem.matchAddress(address, entry))
                return true;
        return false;
    }

    /** The typed entries plus the Package Filter's address. */
    public List<String> entries() {
        if (filterAddress.isEmpty() || addresses.contains(filterAddress))
            return addresses;
        List<String> list = new ArrayList<>(addresses);
        list.add(filterAddress);
        return list;
    }

    /** A Package Filter carrying {@link #filterAddress}, for the ghost slot; empty if there is none. */
    public ItemStack filterStack() {
        if (filterAddress.isEmpty())
            return ItemStack.EMPTY;
        ItemStack stack = AllItems.PACKAGE_FILTER.asStack();
        stack.set(AllDataComponents.PACKAGE_ADDRESS, filterAddress);
        return stack;
    }

    public static boolean isPackageFilter(ItemStack stack) {
        return AllItems.PACKAGE_FILTER.isIn(stack);
    }

    /** The data stored on a Logistics Node or Logistics Filter item. */
    public static AddressFilter of(ItemStack stack) {
        return stack.getOrDefault(LogisticsNodes.ADDRESS_FILTER.get(), EMPTY);
    }

    /** Stores the data on the item; an empty filter removes it, so a cleared item stacks with blank ones. */
    public void applyTo(ItemStack stack) {
        AddressFilter stored = withSmart(false);
        if (stored.isEmpty())
            stack.remove(LogisticsNodes.ADDRESS_FILTER.get());
        else
            stack.set(LogisticsNodes.ADDRESS_FILTER.get(), stored);
    }
}
