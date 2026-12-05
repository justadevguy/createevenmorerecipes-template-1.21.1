package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

/**
 * The Trip Hammer's heads ({@link HammerHead}) and the work the plain hammer head does. In order of priority:
 * <ol>
 * <li><b>Prior-work reset</b>: an item whose {@code minecraft:repair_cost} is above 0, Slag in the supply: one strike
 * sets it to 0 and takes 1 Slag.</li>
 * <li><b>Merge</b>: a damaged item, a second damageable copy of the same item in the supply: one strike fuses them;
 * the result keeps both items' remaining durability plus {@value #MERGE_BONUS_PERCENT}% of the maximum (capped).
 * Enchantments are the union, the higher level wins, and where two are incompatible the anvil item's stays.</li>
 * <li><b>Repair</b>: a damaged item, its repair material ({@code Item.isValidRepairItem}) in the supply: each strike
 * takes 1 material and restores a quarter of the maximum durability (the vanilla anvil's rate).</li>
 * <li><b>Forging</b>: a {@code hammering} recipe for the stack (see {@link HammeringRecipe}); when the hammer's
 * filter is set, only recipes whose first result passes it, else the first by recipe id.</li>
 * </ol>
 * No work ever costs experience or raises the repair cost, and the anvil never wears out.
 */
public final class HammerHeads {

    public static final int MERGE_BONUS_PERCENT = 5;
    /** Strikes restore 1 / REPAIR_DIVISOR of the maximum durability. */
    public static final int REPAIR_DIVISOR = 4;

    private static final Map<String, HammerHead> HEADS = new LinkedHashMap<>();

    /** The plain hammer head. */
    public static final HammerHead HAMMER = register(new HammerHead() {
        @Override
        public String id() {
            return "hammer";
        }

        @Override
        public @Nullable AnvilWork find(TripHammerBlockEntity hammer, ItemStack onAnvil) {
            if (onAnvil.isEmpty())
                return null;
            ItemStack supply = hammer.supply();
            AnvilWork work = anvilJob(onAnvil, supply);
            return work != null ? work : hammer.findForging(onAnvil);
        }
    });

    private HammerHeads() {}

    /** Called from common setup (loads the class, so every head is registered before NBT is read). */
    static void init() {}

    /** Adds a head (call from a static initialiser; ids must be unique). */
    public static HammerHead register(HammerHead head) {
        HEADS.put(head.id(), head);
        return head;
    }

    /** The head saved under {@code id}, or the plain hammer. */
    public static HammerHead byId(String id) {
        return HEADS.getOrDefault(id, HAMMER);
    }

    // ---- Repair, merge, reset -----------------------------------------------------------------------------------

    /** The supply-driven work for this anvil item, or null. */
    public static @Nullable AnvilWork anvilJob(ItemStack onAnvil, ItemStack supply) {
        if (supply.isEmpty())
            return null;
        if (supply.is(OreProcessing.SLAG.get()) && onAnvil.getOrDefault(DataComponents.REPAIR_COST, 0) > 0)
            return RESET;
        if (!onAnvil.isDamageableItem() || !onAnvil.isDamaged())
            return null;
        if (ItemStack.isSameItem(onAnvil, supply) && supply.isDamageableItem())
            return MERGE;
        if (onAnvil.getItem().isValidRepairItem(onAnvil, supply))
            return REPAIR;
        return null;
    }

    public static final AnvilWork RESET = new SupplyJob(AnvilWork.Kind.RESET) {
        @Override
        ItemStack work(ItemStack item, ItemStack supply) {
            item.set(DataComponents.REPAIR_COST, 0);
            return item;
        }
    };

    public static final AnvilWork REPAIR = new SupplyJob(AnvilWork.Kind.REPAIR) {
        @Override
        ItemStack work(ItemStack item, ItemStack supply) {
            int damage = item.getDamageValue();
            int fix = Math.min(damage, Math.max(1, item.getMaxDamage() / REPAIR_DIVISOR));
            item.setDamageValue(damage - fix);
            return item;
        }
    };

    public static final AnvilWork MERGE = new SupplyJob(AnvilWork.Kind.MERGE) {
        @Override
        ItemStack work(ItemStack item, ItemStack supply) {
            return merge(item, supply);
        }
    };

    /** Fuses two damageable copies of one item (see the class comment). */
    public static ItemStack merge(ItemStack item, ItemStack other) {
        ItemStack result = item.copy();
        int max = result.getMaxDamage();
        int remaining = (max - item.getDamageValue()) + (max - other.getDamageValue()) + max * MERGE_BONUS_PERCENT / 100;
        result.setDamageValue(Math.max(0, max - remaining));
        ItemEnchantments extra = EnchantmentHelper.getEnchantmentsForCrafting(other);
        if (!extra.isEmpty())
            EnchantmentHelper.updateEnchantments(result, enchantments -> {
                for (Object2IntMap.Entry<Holder<Enchantment>> entry : extra.entrySet()) {
                    Holder<Enchantment> enchantment = entry.getKey();
                    int level = entry.getIntValue();
                    int current = enchantments.getLevel(enchantment);
                    if (current > 0) {
                        enchantments.set(enchantment, Math.max(current, level));
                        continue;
                    }
                    boolean compatible = true;
                    for (Holder<Enchantment> present : enchantments.keySet())
                        if (!Enchantment.areCompatible(present, enchantment)) {
                            compatible = false;
                            break;
                        }
                    if (compatible && enchantment.value().canEnchant(result))
                        enchantments.set(enchantment, level);
                }
            });
        return result;
    }

    /** One strike, one anvil item, one supply item. */
    private abstract static class SupplyJob implements AnvilWork {
        private final Kind kind;

        SupplyJob(Kind kind) {
            this.kind = kind;
        }

        abstract ItemStack work(ItemStack item, ItemStack supply);

        @Override
        public Kind kind() {
            return kind;
        }

        @Override
        public int strikes() {
            return 1;
        }

        @Override
        public int inputCount() {
            return 1;
        }

        @Override
        public List<ItemStack> apply(TripHammerBlockEntity hammer, ItemStack taken, int runs) {
            ItemStack supply = hammer.takeSupply(1);
            if (supply.isEmpty())
                return List.of(taken);
            return List.of(work(taken.copy(), supply));
        }
    }

    // ---- Forging ------------------------------------------------------------------------------------------------

    /** A {@code hammering} recipe as work. */
    public record Forge(RecipeHolder<HammeringRecipe> holder) implements AnvilWork {
        @Override
        public Kind kind() {
            return Kind.FORGE;
        }

        @Override
        public int strikes() {
            return holder.value().strikes();
        }

        @Override
        public int inputCount() {
            return holder.value().inputCount();
        }

        @Override
        public boolean batchable() {
            return true;
        }

        @Override
        public List<ItemStack> apply(TripHammerBlockEntity hammer, ItemStack taken, int runs) {
            List<ItemStack> out = new ArrayList<>();
            for (int i = 0; i < runs; i++)
                for (ItemStack result : holder.value().rollResults(hammer.getLevel().random))
                    add(out, result);
            return out;
        }

        private static void add(List<ItemStack> out, ItemStack stack) {
            for (ItemStack present : out)
                if (ItemStack.isSameItemSameComponents(present, stack)
                    && present.getCount() + stack.getCount() <= present.getMaxStackSize()) {
                    present.grow(stack.getCount());
                    return;
                }
            out.add(stack.copy());
        }
    }

    /** Every hammering recipe sorted by id (the order an unfiltered hammer tries them). */
    public static List<RecipeHolder<HammeringRecipe>> recipes(Level level) {
        RecipeManager manager = level.getRecipeManager();
        List<RecipeHolder<HammeringRecipe>> list = new ArrayList<>(
            manager.<net.minecraft.world.item.crafting.SingleRecipeInput, HammeringRecipe>getAllRecipesFor(
                TripHammers.HAMMERING.getType()));
        list.sort(Comparator.comparing(holder -> holder.id().toString()));
        return list;
    }
}
