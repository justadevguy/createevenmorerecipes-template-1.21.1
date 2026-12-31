package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

/**
 * The claims of the Gauge Priority extensions (server thread only). A gauge with a Priority plate that is short and about to
 * request claims what one request takes from each network; a gauge of lower priority (a plain gauge is 0) sees the network's
 * stock minus the claims of every higher one, so it cannot take what the higher gauge needs. Each plate refreshes its claims
 * every {@value GaugePriorityBlockEntity#CLAIM_TICKS} ticks and drops them when the gauge is covered, paused, broken or unloaded.
 */
public final class GaugePriorities {

    /** {@code amount} of {@code item} held back on {@code network}. */
    public record Claim(UUID network, ItemStack item, int amount) {}

    private static final Map<GaugePriorityBlockEntity, List<Claim>> BY_OWNER = new IdentityHashMap<>();

    private GaugePriorities() {}

    public static void set(GaugePriorityBlockEntity owner, List<Claim> claims) {
        if (claims.isEmpty())
            BY_OWNER.remove(owner);
        else
            BY_OWNER.put(owner, claims);
    }

    public static void clear(GaugePriorityBlockEntity owner) {
        BY_OWNER.remove(owner);
    }

    /** Items of {@code item} on {@code network} that gauges of a priority above {@code priority} hold back. */
    public static int heldBack(@Nullable UUID network, ItemStack item, int priority) {
        if (BY_OWNER.isEmpty() || network == null || item.isEmpty())
            return 0;
        int sum = 0;
        for (Iterator<Map.Entry<GaugePriorityBlockEntity, List<Claim>>> it = BY_OWNER.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<GaugePriorityBlockEntity, List<Claim>> entry = it.next();
            GaugePriorityBlockEntity owner = entry.getKey();
            if (owner.isRemoved() || !owner.isAttached()) {
                it.remove();
                continue;
            }
            if (owner.priority() <= priority)
                continue;
            for (Claim claim : entry.getValue())
                if (claim.network().equals(network) && ItemStack.isSameItemSameComponents(claim.item(), item))
                    sum += claim.amount();
        }
        return sum;
    }

    /** Server stopped: forget everything. */
    public static void reset() {
        BY_OWNER.clear();
    }
}
