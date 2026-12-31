package com.more_recipes.even_more_recipes.network.dispatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;

import org.jetbrains.annotations.Nullable;

/**
 * The Dispatch Core's planning, with no Minecraft types so it can be tested on its own. {@code K} identifies an item.
 * <p>
 * For each goal (item, target) with stock below target: the ports whose product is that item are sorted idle first, then
 * by fewest open orders, and given crafts (up to each one's {@code maxCrafts}) until the deficit is covered. If a port's
 * ingredients are short in stock and another port makes the ingredient, that ingredient becomes a sub-goal first
 * (at most {@link #MAX_DEPTH} levels deep, never an item already being planned: no cycles). An ingredient nothing makes,
 * or that is too deep or cyclic, is reported as missing and never ordered: the port gets only as many crafts as the stock
 * already allows. Every port that makes a goal item, or an ingredient on the way to one (down to the depth limit), is
 * "managed": it appears in {@link Plan#demand} (0 when it has nothing to do), which the caller applies to the ports.
 */
public final class DispatchPlanner<K> {

    public static final int MAX_DEPTH = 3;

    /** An ingredient of one craft: any of {@code options} will do, {@code count} of them. */
    public record Need<K>(List<K> options, int count) {}

    public record Goal<K>(@Nullable K item, int target) {}

    public interface PortInfo<K> {
        /** A stable unique key (also the tie-break of the order). */
        String id();

        K product();

        /** Items of the product one craft makes (at least 1). */
        int outputPerCraft();

        /** Most crafts the port keeps stocked at once. */
        int maxCrafts();

        int openOrders();

        /** Whether it has a machine, a recipe and a Frogport (it can run at all). */
        boolean usable();

        List<Need<K>> needs();
    }

    public enum Kind { SATISFIED, PRODUCING, MISSING, NO_PORT, LOW }

    /** {@code ports}: ports given crafts for this goal, sub-goals included. {@code missing}: the item short, when MISSING. */
    public record Result<K>(Kind kind, int stock, int ports, @Nullable K missing) {}

    /** {@code demand}: crafts per managed port id. */
    public record Plan<K>(List<Result<K>> results, Map<String, Integer> demand) {}

    private final ToIntFunction<K> stock;
    private final List<PortInfo<K>> ports;
    private final Map<K, Integer> reserved = new HashMap<>();
    private final Map<String, Integer> demand = new LinkedHashMap<>();

    private final int maxDepth;

    private DispatchPlanner(List<PortInfo<K>> ports, ToIntFunction<K> stock, int maxDepth) {
        this.ports = ports;
        this.stock = stock;
        this.maxDepth = maxDepth;
    }

    public static <K> Plan<K> plan(List<Goal<K>> goals, List<PortInfo<K>> ports, ToIntFunction<K> stock) {
        return plan(goals, ports, stock, MAX_DEPTH);
    }

    /** As {@link #plan(List, List, ToIntFunction)} with sub-goals up to {@code maxDepth} levels deep. */
    public static <K> Plan<K> plan(List<Goal<K>> goals, List<PortInfo<K>> ports, ToIntFunction<K> stock, int maxDepth) {
        DispatchPlanner<K> planner = new DispatchPlanner<>(ports, stock, maxDepth);
        for (Goal<K> goal : goals)
            if (goal.item() != null)
                planner.manage(goal.item(), 0, new HashSet<>());
        List<Result<K>> results = new ArrayList<>();
        for (Goal<K> goal : goals) {
            if (goal.item() == null) {
                results.add(new Result<>(Kind.SATISFIED, 0, 0, null));
                continue;
            }
            int have = stock.applyAsInt(goal.item());
            if (have >= goal.target()) {
                results.add(new Result<>(Kind.SATISFIED, have, 0, null));
                continue;
            }
            Sub<K> sub = planner.produce(goal.item(), goal.target() - have, 0, new LinkedHashSet<>());
            Kind kind;
            if (sub.ports > 0)
                kind = Kind.PRODUCING;
            else if (sub.missing != null)
                kind = Kind.MISSING;
            else
                kind = Kind.NO_PORT;
            results.add(new Result<>(kind, have, sub.ports, kind == Kind.MISSING ? sub.missing : null));
        }
        return new Plan<>(results, planner.demand);
    }

    /** Puts every port of {@code item} and, down to the depth limit, of its ingredients into the managed set. */
    private void manage(K item, int depth, Set<K> seen) {
        if (!seen.add(item))
            return;
        for (PortInfo<K> port : portsOf(item)) {
            demand.putIfAbsent(port.id(), 0);
            if (depth < maxDepth)
                for (Need<K> need : port.needs())
                    for (K option : need.options())
                        manage(option, depth + 1, seen);
        }
    }

    private List<PortInfo<K>> portsOf(K item) {
        List<PortInfo<K>> found = new ArrayList<>();
        for (PortInfo<K> port : ports)
            if (port.usable() && item.equals(port.product()))
                found.add(port);
        found.sort(Comparator.<PortInfo<K>, Boolean>comparing(p -> p.openOrders() > 0)
            .thenComparingInt(PortInfo::openOrders).thenComparing(PortInfo::id));
        return found;
    }

    private record Sub<K>(int ports, @Nullable K missing) {}

    private int available(K item) {
        return stock.applyAsInt(item) - reserved.getOrDefault(item, 0);
    }

    /** Gives the ports of {@code item} crafts for {@code deficit} more items. */
    private Sub<K> produce(K item, int deficit, int depth, Set<K> path) {
        List<PortInfo<K>> candidates = portsOf(item);
        if (candidates.isEmpty())
            return new Sub<>(0, null);
        path.add(item);
        int used = 0;
        K missing = null;
        int craftsLeft = ceilDiv(deficit, Math.max(1, candidates.get(0).outputPerCraft()));
        for (PortInfo<K> port : candidates) {
            if (craftsLeft <= 0)
                break;
            int crafts = Math.min(craftsLeft, Math.max(1, port.maxCrafts()));
            int feasible = crafts;
            Need<K> limiting = null;
            K bestOfLimiting = null;
            int shortBy = 0;
            for (Need<K> need : port.needs()) {
                K best = bestOption(need);
                int have = best == null ? 0 : Math.max(0, available(best));
                int canMake = have / need.count();
                if (canMake < feasible) {
                    feasible = canMake;
                    limiting = need;
                    bestOfLimiting = best;
                    shortBy = need.count() * crafts - have;
                }
            }
            if (feasible > 0) {
                for (Need<K> need : port.needs()) {
                    K best = bestOption(need);
                    if (best != null)
                        reserved.merge(best, need.count() * feasible, Integer::sum);
                }
                demand.merge(port.id(), feasible, Integer::sum);
                used++;
                craftsLeft -= feasible;
            }
            if (feasible < crafts) {
                // Short on an ingredient: raise a sub-goal for it (if some port makes it), then stop with this item;
                // the next cycle runs the rest once the ingredient is in stock.
                K gap = null;
                boolean raised = false;
                if (limiting != null && depth < maxDepth) {
                    for (K option : orderedOptions(limiting, bestOfLimiting)) {
                        if (path.contains(option))
                            continue;
                        Sub<K> sub = produce(option, shortBy, depth + 1, path);
                        if (sub.ports > 0) {
                            used += sub.ports;
                            raised = true;
                            break;
                        }
                        if (sub.missing != null && gap == null)
                            gap = sub.missing;
                    }
                }
                if (!raised && gap == null && limiting != null)
                    gap = bestOfLimiting != null ? bestOfLimiting : limiting.options().isEmpty() ? null : limiting.options().get(0);
                if (!raised && missing == null)
                    missing = gap;
                break;
            }
        }
        path.remove(item);
        return new Sub<>(used, missing);
    }

    /** The option of {@code need} with the most stock left (the first on a tie). */
    @Nullable
    private K bestOption(Need<K> need) {
        K best = null;
        int bestCount = Integer.MIN_VALUE;
        for (K option : need.options()) {
            int count = available(option);
            if (count > bestCount) {
                best = option;
                bestCount = count;
            }
        }
        return best;
    }

    /** The options in the order sub-goals are tried: the one with most stock first. */
    private List<K> orderedOptions(Need<K> need, @Nullable K best) {
        List<K> ordered = new ArrayList<>();
        if (best != null)
            ordered.add(best);
        for (K option : need.options())
            if (!option.equals(best))
                ordered.add(option);
        return ordered;
    }

    private static int ceilDiv(int a, int b) {
        return (a + b - 1) / b;
    }
}
