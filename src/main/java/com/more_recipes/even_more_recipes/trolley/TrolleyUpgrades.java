package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.trolley.TrolleyUpgrade.Family;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The rules for putting upgrades on a trolley and taking them off, shared by the anvil and the Upgrade Bench. */
public final class TrolleyUpgrades {

    private TrolleyUpgrades() {}

    /** A Tanker Trolley has no item slots, so it takes no Rack and no Cargo Filter. */
    public static boolean applies(ItemStack trolley, Family family) {
        return trolley.getItem() instanceof TrolleyItem
            && !(TankerTrolleyItem.is(trolley) && (family == Family.RACK || family == Family.FILTER));
    }

    /** Whether an upgrade item is ready to install: an Address Plate needs a name, a Cargo Filter a filter. */
    public static boolean written(ItemStack upgrade) {
        if (!(upgrade.getItem() instanceof TrolleyUpgradeItem item))
            return false;
        return switch (item.upgrade()) {
            case ADDRESS_PLATE -> !plateOf(upgrade).isEmpty();
            case CARGO_FILTER -> upgrade.has(Trolleys.FILTER);
            default -> true;
        };
    }

    /** The address written on an Address Plate (its anvil name), "" for a blank one. */
    public static String plateOf(ItemStack plate) {
        return plate.has(DataComponents.CUSTOM_NAME) ? plate.getHoverName().getString().trim() : "";
    }

    /** Whether the anvil may put {@code upgrade} on the trolley: a higher tier, or a plate / filter that says something else. */
    public static boolean canInstall(ItemStack trolley, ItemStack upgrade) {
        if (!written(upgrade))
            return false;
        TrolleyUpgrade next = ((TrolleyUpgradeItem) upgrade.getItem()).upgrade();
        if (!applies(trolley, next.family()))
            return false;
        TrolleyUpgrade now = TrolleyUpgrade.on(trolley, next.family());
        if (now == null || now.tier() < next.tier())
            return true;
        return switch (next) {
            case ADDRESS_PLATE -> !plateOf(upgrade).equals(trolley.getOrDefault(Trolleys.PLATE, ""));
            case CARGO_FILTER -> !upgrade.get(Trolleys.FILTER).equals(trolley.get(Trolleys.FILTER));
            default -> false;
        };
    }

    /** Whether the family's upgrade can become {@code to} (null = none): a smaller Rack must still hold the cargo. */
    public static boolean canChange(ItemStack trolley, Family family, TrolleyUpgrade to) {
        if (family != Family.RACK || !(trolley.getItem() instanceof TrolleyItem item))
            return true;
        int used = 0;
        for (ItemStack stack : TrolleyItem.cargo(trolley))
            if (!stack.isEmpty())
                used++;
        return used <= item.slots() + Trolleys.rackSlots(to);
    }

    /**
     * Replaces the trolley's upgrade of one family with {@code next} (empty = takes it off) and returns the old one as an item
     * (empty when there was none). Ask {@link #canChange} first: a smaller Rack moves the cargo together, it never drops any.
     */
    public static ItemStack change(ItemStack trolley, Family family, ItemStack next) {
        ItemStack old = installed(trolley, family);
        TrolleyUpgrade to = next.getItem() instanceof TrolleyUpgradeItem item ? item.upgrade() : null;
        if (family == Family.RACK) {
            List<ItemStack> cargo = new ArrayList<>(TrolleyItem.cargo(trolley));
            cargo.removeIf(ItemStack::isEmpty);
            TrolleyItem.setCargo(trolley, cargo);
        }
        int mask = trolley.getOrDefault(Trolleys.UPGRADES, 0);
        for (TrolleyUpgrade upgrade : TrolleyUpgrade.values())
            if (upgrade.family() == family)
                mask &= ~upgrade.bit();
        if (to != null)
            mask |= to.bit();
        if (mask == 0)
            trolley.remove(Trolleys.UPGRADES);
        else
            trolley.set(Trolleys.UPGRADES, mask);
        if (family == Family.PLATE) {
            if (to == null)
                trolley.remove(Trolleys.PLATE);
            else
                trolley.set(Trolleys.PLATE, plateOf(next));
        } else if (family == Family.FILTER) {
            if (to == null)
                trolley.remove(Trolleys.FILTER);
            else
                trolley.set(Trolleys.FILTER, next.get(Trolleys.FILTER));
        }
        return old;
    }

    /** The trolley's upgrade of a family as the item it came from (a plate with its address, a filter with its filter), or empty. */
    public static ItemStack installed(ItemStack trolley, Family family) {
        TrolleyUpgrade upgrade = TrolleyUpgrade.on(trolley, family);
        if (upgrade == null)
            return ItemStack.EMPTY;
        ItemStack item = new ItemStack(Trolleys.upgradeItem(upgrade));
        write(item, trolley.getOrDefault(Trolleys.PLATE, ""), trolley.get(Trolleys.FILTER));
        return item;
    }

    /** Writes an address on an Address Plate or a filter on a Cargo Filter; every other upgrade stays as it is. */
    static void write(ItemStack upgrade, String plate, CargoFilter filter) {
        if (!(upgrade.getItem() instanceof TrolleyUpgradeItem item))
            return;
        if (item.upgrade() == TrolleyUpgrade.ADDRESS_PLATE && !plate.isEmpty())
            upgrade.set(DataComponents.CUSTOM_NAME, Component.literal(plate));
        else if (item.upgrade() == TrolleyUpgrade.CARGO_FILTER && filter != null)
            upgrade.set(Trolleys.FILTER, filter);
    }

    /** The tooltip line of one upgrade on a trolley. */
    static Component describe(TrolleyUpgrade upgrade, String plate, CargoFilter filter) {
        String key = "createevenmorerecipes.trolley.upgrade." + upgrade.id();
        return switch (upgrade) {
            case ADDRESS_PLATE -> Component.translatable(key, plate);
            case CARGO_FILTER -> Component.translatable(key, filter == null ? Component.literal("-") : filter.name());
            default -> Component.translatable(key);
        };
    }
}
