package com.more_recipes.even_more_recipes.awayfactory;

import com.simibubi.create.AllTags;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Decides what a measured factory may be paid: every output must follow from the items that left the input storages through real
 * recipes that the machines standing there can run. The price of an output is what the best such chain needs on average (chance
 * results at their average, by-products of a run used once), and never less than what the factory was seen to use. So items slipped
 * in by hand only make the Ledger pay by the recipes instead.
 */
public final class RecipeSolver {

    /** Longest chain of recipes from an input to an output. */
    private static final int DEPTH = 16;
    /** Steps one output may take to work out; a chain that branches further is not paid. */
    private static final int BUDGET = 20000;

    /** How many by-product routes one output may use, and how many recipes long each may be. */
    private static final int SPARE_ROUTES = 4;
    private static final int SPARE_DEPTH = 4;
    private static final double TINY = 1e-9;

    private record Need(List<Object> options, double amount) {}

    private record Made(Object key, double amount) {}

    private record Step(Recipe<?> recipe, RecipeType<?> type, double runs) {}

    /** One recipe with average amounts; items count in pieces, fluids in mB. */
    private record Entry(List<Need> needs, List<Made> makes, List<Step> steps) {}

    /**
     * The cheapest way found to one item or fluid. {@code through} is everything the chain passes, itself included: no chain passes
     * the same thing twice, so a recipe that multiplies its own input (crops, cultures) never makes an output look free.
     */
    private record Way(Object key, double cost, @Nullable Entry entry, List<Way> from, double yield, int round, Set<Object> through) {
        static Way source(Object key, double cost) {
            return new Way(key, cost, null, List.of(), 1, 0, Set.of(key));
        }
    }

    /**
     * @param paid       outputs a recipe chain explains
     * @param costs      input items per whole measurement
     * @param speedLimit 1, or less if the machines could not have run that fast
     */
    public record Plan(Set<Object> paid, Map<Object, Double> costs, double speedLimit, boolean noFuel) {}

    private static @Nullable RecipeManager indexedFor;
    private static final Map<RecipeType<?>, List<Entry>> INDEX = new HashMap<>();

    public static Plan solve(ServerLevel level, FactoryMachines.Scan machines, Measurement measured) {
        List<Entry> entries = entries(level, machines);
        Map<Object, Way> ways = new HashMap<>();
        // scarce inputs weigh more, so the cheapest chain is the one that fits what the factory really used
        measured.inputs.forEach((item, count) -> ways.put(item, Way.source(item, 1.0 / count)));
        ways.put(Fluids.WATER, Way.source(Fluids.WATER, 0)); // endless in the world
        extendAll(ways, entries, DEPTH);
        Map<Object, Long> outputs = measured.outputTotals();
        List<Way> wanted = new ArrayList<>();
        for (Object item : outputs.keySet())
            if (ways.containsKey(item))
                wanted.add(ways.get(item));
        // only recipes everything of which can be had here may turn by-products into outputs
        List<Entry> usable = entries.stream().filter(entry -> entry.needs.stream().allMatch(
            need -> need.options.stream().anyMatch(ways::containsKey))).toList();

        // which output is worked out first decides how well by-products are used: the cheapest of a few orders counts
        Comparator<Way> byPrice = Comparator.comparingDouble((Way way) -> way.cost * outputs.get(way.key));
        Explosion total = null;
        Set<Object> paid = Set.of();
        Comparator<Way> longest = Comparator.comparingInt(way -> -way.round);
        List<Comparator<Way>> orders = wanted.size() < 2 ? List.of(byPrice)
            : List.of(Comparator.comparingDouble(Way::yield).thenComparing(longest), longest.thenComparing(byPrice), byPrice);
        for (Comparator<Way> order : orders) {
            Explosion next = new Explosion();
            Set<Object> done = new HashSet<>();
            for (Way way : wanted.stream().sorted(order).toList()) {
                Explosion with = next.with(way, outputs.get(way.key), usable);
                if (with == null)
                    continue;
                next = with;
                done.add(way.key);
            }
            if (total == null || done.size() > paid.size()
                || done.size() == paid.size() && next.price(measured.inputs) < total.price(measured.inputs)) {
                total = next;
                paid = done;
            }
        }
        Map<Object, Double> costs = new HashMap<>();
        measured.inputs.forEach((item, count) -> costs.put(item, (double) count));
        total.taken.forEach((key, count) -> {
            if (measured.inputs.containsKey(key))
                costs.merge(key, count, Math::max);
        });

        Map<RecipeType<?>, Double> busy = new HashMap<>();
        total.runs.forEach((entry, runs) -> {
            for (Step step : entry.steps)
                busy.merge(step.type, runs * step.runs / machines.rate(step.type, step.recipe), Double::sum);
        });
        double busiest = busy.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        boolean heated = total.runs.keySet().stream().flatMap(entry -> entry.steps.stream()).anyMatch(
            step -> step.recipe instanceof ProcessingRecipe<?, ?> processing && processing.getRequiredHeat() != HeatCondition.NONE);
        boolean noFuel = heated && machines.burners() > 0 && !chargeFuel(costs, total.taken, machines.burners() * measured.ticks);
        return new Plan(paid, costs, busiest <= measured.ticks ? 1 : measured.ticks / busiest, noFuel);
    }

    /**
     * A burner can be filled before measuring, so fuel is charged for every burner and the whole measurement: more of the fuel the
     * factory was seen to take. A measured fluid that no recipe uses counts as liquid fuel. False if no fuel was seen at all.
     */
    private static boolean chargeFuel(Map<Object, Double> costs, Map<Object, Double> used, long burnTicks) {
        Item best = null;
        double seen = 0;
        boolean liquid = false;
        for (Map.Entry<Object, Double> cost : costs.entrySet()) {
            if (used.containsKey(cost.getKey()))
                continue;
            if (cost.getKey() instanceof Item item) {
                int burn = burnTime(item);
                seen += burn * cost.getValue();
                if (burn > 0 && (best == null || burn > burnTime(best)))
                    best = item;
            } else {
                liquid = true;
            }
        }
        if (best != null && seen < burnTicks)
            costs.merge(best, (burnTicks - seen) / burnTime(best), Double::sum);
        return best != null || liquid;
    }

    private static int burnTime(Item item) {
        ItemStack stack = new ItemStack(item);
        return stack.is(AllTags.AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.tag) ? 3200 : stack.getBurnTime(null);
    }

    /** Works outwards from what is there, one recipe further each round, keeping the cheapest way to everything reached. */
    private static void extendAll(Map<Object, Way> ways, List<Entry> entries, int rounds) {
        boolean changed = true;
        for (int round = 1; round <= rounds && changed; round++) {
            changed = false;
            for (Entry entry : entries)
                changed |= extend(ways, entry, round);
        }
    }

    private static boolean extend(Map<Object, Way> ways, Entry entry, int round) {
        double cost = 0;
        List<Way> from = new ArrayList<>(entry.needs.size());
        for (Need need : entry.needs) {
            Way cheapest = null;
            for (Object option : need.options) {
                Way way = ways.get(option);
                if (way != null && (cheapest == null || way.cost < cheapest.cost))
                    cheapest = way;
            }
            if (cheapest == null)
                return false;
            cost += cheapest.cost * need.amount;
            from.add(cheapest);
        }
        boolean changed = false;
        for (Made made : entry.makes) {
            double each = cost / made.amount;
            if (each <= 0 && made.key instanceof Item)
                continue; // an item from water alone: never paid, and it must not hide the way from real inputs
            Way old = ways.get(made.key);
            if ((old == null || each < old.cost * (1 - 1e-6)) && from.stream().noneMatch(way -> way.through.contains(made.key))) {
                Set<Object> through = new HashSet<>();
                from.forEach(way -> through.addAll(way.through));
                through.add(made.key);
                ways.put(made.key, new Way(made.key, each, entry, from, made.amount, round, through));
                changed = true;
            }
        }
        return changed;
    }

    /** Adds up what a list of outputs takes; what a run makes besides is kept and used before more is made. */
    private static class Explosion {
        final Map<Object, Double> taken = new HashMap<>();
        final Map<Object, Double> spare = new HashMap<>();
        final Map<Entry, Double> runs = new IdentityHashMap<>();
        int budget = BUDGET;

        Explosion() {}

        Explosion(Explosion other) {
            taken.putAll(other.taken);
            spare.putAll(other.spare);
            runs.putAll(other.runs);
        }

        /** What the inputs taken are worth, each item weighed as in the search for the cheapest way. */
        double price(Map<Object, Long> inputs) {
            double sum = 0;
            for (Map.Entry<Object, Double> each : taken.entrySet())
                if (inputs.containsKey(each.getKey()))
                    sum += each.getValue() / inputs.get(each.getKey());
            return sum;
        }

        /** This plus one more output, first out of by-products (also worked on further), then the cheapest way; null = too long. */
        @Nullable
        Explosion with(Way way, double amount, List<Entry> usable) {
            Explosion now = new Explosion(this);
            for (int route = 0; route < SPARE_ROUTES && amount > TINY && !now.spare.isEmpty(); route++) {
                Map<Object, Way> fromSpare = new HashMap<>();
                now.spare.forEach((key, count) -> {
                    if (count > TINY)
                        fromSpare.put(key, Way.source(key, 1 / count));
                });
                fromSpare.putIfAbsent(Fluids.WATER, Way.source(Fluids.WATER, 0));
                extendAll(fromSpare, usable, SPARE_DEPTH);
                Way cheapest = fromSpare.get(way.key);
                Explosion one = new Explosion();
                if (cheapest == null || !one.make(cheapest, 1))
                    break;
                double possible = amount;
                for (Map.Entry<Object, Double> need : one.taken.entrySet())
                    if (need.getKey() != Fluids.WATER)
                        possible = Math.min(possible, now.spare.getOrDefault(need.getKey(), 0.0) / need.getValue());
                Explosion next = new Explosion(now);
                if (possible <= TINY || !next.make(cheapest, possible) || !next.coveredBySpare(now, possible))
                    break;
                now = next;
                amount -= possible;
            }
            return amount <= TINY || now.make(way, amount) ? now : null;
        }

        /** Whether this took no more input than {@code before} did, rounding aside: by-products really covered it. */
        private boolean coveredBySpare(Explosion before, double scale) {
            for (Map.Entry<Object, Double> each : taken.entrySet()) {
                double more = each.getValue() - before.taken.getOrDefault(each.getKey(), 0.0);
                if (each.getKey() == Fluids.WATER)
                    continue;
                if (more > 1e-6 * Math.max(1, scale))
                    return false;
                if (more > 0)
                    each.setValue(before.taken.getOrDefault(each.getKey(), 0.0));
            }
            taken.values().removeIf(count -> count <= 0);
            return true;
        }

        boolean make(Way way, double amount) {
            if (--budget < 0)
                return false;
            double have = spare.getOrDefault(way.key, 0.0);
            double used = Math.min(have, amount);
            if (used > 0)
                spare.put(way.key, have - used);
            amount -= used;
            if (amount <= TINY)
                return true;
            if (way.entry == null) {
                taken.merge(way.key, amount, Double::sum);
                return true;
            }
            double times = amount / way.yield;
            for (int i = 0; i < way.from.size(); i++)
                if (!make(way.from.get(i), way.entry.needs.get(i).amount * times))
                    return false;
            runs.merge(way.entry, times, Double::sum);
            for (Made made : way.entry.makes)
                spare.merge(made.key, made.amount * times, Double::sum);
            spare.merge(way.key, -amount, Double::sum);
            return true;
        }
    }

    // ---- the recipes ----

    private static List<Entry> entries(ServerLevel level, FactoryMachines.Scan machines) {
        RecipeManager manager = level.getRecipeManager();
        if (indexedFor != manager) { // a new one after every datapack reload
            INDEX.clear();
            indexedFor = manager;
        }
        Set<RecipeType<?>> types = new HashSet<>(machines.byType().keySet());
        types.add(AllRecipeTypes.SEQUENCED_ASSEMBLY.getType());
        List<Entry> found = new ArrayList<>();
        for (RecipeType<?> type : types)
            for (Entry entry : INDEX.computeIfAbsent(type, t -> index(level, manager, t)))
                if (entry.steps.stream().allMatch(step -> machines.canRun(step.type, step.recipe)))
                    found.add(entry);
        return found;
    }

    /** Forgets the recipes with the world that had them. */
    static void clear() {
        INDEX.clear();
        indexedFor = null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Entry> index(ServerLevel level, RecipeManager manager, RecipeType<?> type) {
        List<Entry> entries = new ArrayList<>();
        for (RecipeHolder<?> holder : (List<RecipeHolder<?>>) (List) manager.getAllRecipesFor((RecipeType) type)) {
            Entry entry = entry(level, holder.value());
            if (entry != null)
                entries.add(entry);
        }
        return entries;
    }

    /** The recipe with average amounts, or null if it cannot be judged (special recipes, inputs or results with data of their own). */
    @Nullable
    private static Entry entry(ServerLevel level, Recipe<?> recipe) {
        List<Need> needs = new ArrayList<>();
        List<Made> makes = new ArrayList<>();
        if (recipe instanceof SequencedAssemblyRecipe assembly) {
            if (!addNeed(needs, assembly.getIngredient(), 1))
                return null;
            List<Step> steps = new ArrayList<>();
            for (SequencedRecipe<?> sequenced : assembly.getSequence()) {
                ProcessingRecipe<?, ?> step = sequenced.getRecipe();
                steps.add(new Step(step, step.getType(), assembly.getLoops()));
                if (!addNeeds(needs, step, 1, assembly.getLoops())) // the first ingredient is the item in the works
                    return null;
            }
            double weights = assembly.resultPool.stream().mapToDouble(ProcessingOutput::getChance).sum();
            for (ProcessingOutput output : assembly.resultPool)
                addMade(makes, output.getStack(), output.getChance() / weights);
            return makes.isEmpty() ? null : new Entry(needs, makes, steps);
        }
        if (recipe.isSpecial() && !(recipe instanceof ProcessingRecipe<?, ?>))
            return null;
        if (recipe instanceof ProcessingRecipe<?, ?> processing) {
            if (!addNeeds(needs, processing, 0, 1))
                return null;
            for (ProcessingOutput output : processing.getRollableResults())
                addMade(makes, output.getStack(), output.getChance());
            for (FluidStack fluid : processing.getFluidResults())
                if (!fluid.isEmpty() && fluid.isComponentsPatchEmpty())
                    makes.add(new Made(fluid.getFluid(), fluid.getAmount()));
        } else {
            for (Ingredient ingredient : recipe.getIngredients()) {
                if (!addNeed(needs, ingredient, 1))
                    return null;
                ItemStack[] items = ingredient.getItems();
                if (recipe instanceof CraftingRecipe && items.length > 0 && items[0].hasCraftingRemainingItem())
                    addMade(makes, items[0].getCraftingRemainingItem(), 1);
            }
            addMade(makes, recipe.getResultItem(level.registryAccess()), 1);
        }
        return needs.isEmpty() || makes.isEmpty() ? null : new Entry(needs, makes, List.of(new Step(recipe, recipe.getType(), 1)));
    }

    private static boolean addNeeds(List<Need> needs, ProcessingRecipe<?, ?> recipe, int first, int times) {
        for (int i = first; i < recipe.getIngredients().size(); i++) {
            boolean kept = i == 1 && recipe instanceof ItemApplicationRecipe application && application.shouldKeepHeldItem();
            if (!kept && !addNeed(needs, recipe.getIngredients().get(i), times))
                return false;
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            List<Object> options = new ArrayList<>();
            for (FluidStack stack : fluid.getFluids())
                if (stack.isComponentsPatchEmpty())
                    options.add(stack.getFluid());
            if (options.isEmpty())
                return false;
            needs.add(new Need(options, (double) fluid.amount() * times));
        }
        return true;
    }

    private static boolean addNeed(List<Need> needs, Ingredient ingredient, double amount) {
        if (ingredient == Ingredient.EMPTY || !ingredient.isCustom() && ingredient.getValues().length == 0)
            return true; // a blank slot
        List<Object> options = new ArrayList<>();
        for (ItemStack stack : ingredient.getItems())
            if (stack.isComponentsPatchEmpty() && !stack.is(Items.BARRIER)) // the barrier stands for an empty tag
                options.add(stack.getItem());
        if (options.isEmpty())
            return false;
        needs.add(new Need(options, amount));
        return true;
    }

    private static void addMade(List<Made> makes, ItemStack stack, double chance) {
        double amount = stack.getCount() * chance;
        if (!stack.isEmpty() && stack.isComponentsPatchEmpty() && amount > 0)
            makes.add(new Made(stack.getItem(), amount));
    }

    private RecipeSolver() {}
}
