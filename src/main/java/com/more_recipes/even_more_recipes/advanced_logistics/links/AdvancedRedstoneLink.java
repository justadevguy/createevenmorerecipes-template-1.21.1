package com.more_recipes.even_more_recipes.advanced_logistics.links;

import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Redstone Link helpers (the mixin package can't hold helper classes).
 * <p>
 * Range: Create links reach {@code linkRange} blocks (server config, default 256). Two links are in range of each
 * other regardless of distance when <b>either</b> one is advanced, so an advanced link works like a radio tower and
 * Linked Controllers reach it from anywhere. Create keeps networks per level, so dimensions stay separate, and links
 * only count while their chunks are loaded. {@code RedstoneLinkNetworkHandlerMixin} applies this to Create's
 * {@code withinRange}.
 * <p>
 * Power: Create hands every receiver the power it computed around the link that changed, not around the receiver.
 * With an advanced link in the network that would leak signals between regular links far apart, so receivers next
 * to an advanced link get their power recomputed from their own point of view ({@link #powerFor}).
 */
public final class AdvancedRedstoneLink {

    public static boolean isAdvanced(IRedstoneLinkable link) {
        return link instanceof LinkBehaviour behaviour && behaviour.blockEntity instanceof AdvancedRedstoneLinkBlockEntity;
    }

    /** The range policy: either end advanced. */
    public static boolean unlimited(IRedstoneLinkable from, IRedstoneLinkable to) {
        return isAdvanced(from) || isAdvanced(to);
    }

    /**
     * Create's configured range (boxed, as Create's config getter returns it), unlimited when either link is
     * advanced. Create compares squared distances, so {@code Integer.MAX_VALUE} is far beyond any world.
     */
    public static Object range(Object configValue, IRedstoneLinkable from, IRedstoneLinkable to) {
        return unlimited(from, to) ? (Object) Integer.MAX_VALUE : configValue;
    }

    /** The strongest signal transmitted to {@code receiver} by the links in range of it. */
    public static int powerFor(LevelAccessor level, IRedstoneLinkable receiver) {
        Set<IRedstoneLinkable> network = Create.REDSTONE_LINK_NETWORK_HANDLER.getNetworkOf(level, receiver);
        int power = 0;
        for (IRedstoneLinkable other : network) {
            if (power >= 15)
                break;
            if (other.isAlive() && RedstoneLinkNetworkHandler.withinRange(receiver, other))
                power = Math.max(power, other.getTransmittedStrength());
        }
        return power;
    }

    /** Create's "is this a Redstone Link" block check, also accepting the Advanced Redstone Link. */
    public static boolean isRedstoneLink(Object entry, BlockState state, boolean original) {
        return original || entry == AllBlocks.REDSTONE_LINK && state.getBlock() instanceof AdvancedRedstoneLinkBlock;
    }

    private AdvancedRedstoneLink() {}
}
