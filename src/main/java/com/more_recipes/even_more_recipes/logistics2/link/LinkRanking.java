package com.more_recipes.even_more_recipes.logistics2.link;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Priority Link and Reserve Link: which links Create asks first. Two hooks, both in mixins:
 * <ul>
 * <li>{@code LogisticallyLinkedBehaviour.getAllPresent(freq, true)} sorts the network's links by their redstone power
 * (a powered link is asked later). {@link #comparator} puts the rank first and keeps Create's order within a rank;</li>
 * <li>{@code LogisticsManager.findPackagersForRequest} picks one random link from each group of links on the same
 * inventory. {@link #pick} keeps that random choice but only among the best-ranked links of the group.</li>
 * </ul>
 * A plain Stock Link is rank 0; a Network Gateway's stand-in links are rank 2 (after Reserve Links). The rank never changes which items a link offers, only the order links are asked in.
 */
public final class LinkRanking {

    public static int rank(LogisticallyLinkedBehaviour link) {
        // A Network Gateway's stand-in for a link of another network: after everything the network holds itself.
        if (link instanceof com.more_recipes.even_more_recipes.logistics2.gateway.GatewayLink)
            return com.more_recipes.even_more_recipes.logistics2.gateway.GatewayLink.RANK;
        return link.blockEntity != null && link.blockEntity.getBlockState().getBlock() instanceof LinkRank r ? r.rank() : 0;
    }

    public static boolean isRankedLink(BlockState state) {
        return state.getBlock() instanceof LinkRank;
    }

    /** Create's comparator, with the rank in front. */
    public static Comparator<LogisticallyLinkedBehaviour> comparator(Comparator<LogisticallyLinkedBehaviour> create) {
        return Comparator.comparingInt(LinkRanking::rank).thenComparing(create);
    }

    /**
     * Create's random pick from {@code group} (its random index, {@code index}), narrowed to the group's best-ranked
     * links. The group itself when all share a rank, so the usual case is exactly Create's behaviour.
     */
    public static Object pick(List<?> group, int index) {
        int best = Integer.MAX_VALUE;
        boolean mixed = false;
        for (Object o : group) {
            int r = o instanceof LogisticallyLinkedBehaviour link ? rank(link) : 0;
            if (best != Integer.MAX_VALUE && r != best)
                mixed = true;
            best = Math.min(best, r);
        }
        if (!mixed)
            return group.get(index);
        final int bestRank = best;
        List<?> top = group.stream()
            .filter(o -> o instanceof LogisticallyLinkedBehaviour link && rank(link) == bestRank)
            .collect(Collectors.toList());
        return top.get(Math.floorMod(index, top.size()));
    }

    private LinkRanking() {}
}
