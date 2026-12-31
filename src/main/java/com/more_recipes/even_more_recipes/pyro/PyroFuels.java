package com.more_recipes.even_more_recipes.pyro;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The Pyro fuel table: what burning a fuel leaves behind. {@code soot} and {@code ash} are items per 1000 burn ticks (a Fire Pit,
 * Bonfire or Ash Pan multiplies them by the ticks it burned); {@code burn} is the burn time in ticks (0 = the item's own furnace
 * fuel time). An item that is not listed uses the defaults. Our new fuels get their furnace burn time from
 * {@code data/neoforge/data_maps/item/furnace_fuels.json}, written by {@code tools/pyro/gen_pyro_chat1.py}: change both together,
 * and the lang text (JEI info pages quote these numbers).
 */
public final class PyroFuels {

    /** Items per 1000 burn ticks for an unlisted fuel (a stack of 64 coal, 102,400 ticks, leaves 25 Wood Ash and 5 Soot). */
    public static final float DEFAULT_SOOT = 0.05f;
    public static final float DEFAULT_ASH = 0.25f;

    public record Fuel(int burn, float soot, float ash) {}

    private static Map<Item, Fuel> table;

    private PyroFuels() {}

    private static Map<Item, Fuel> table() {
        if (table == null) {
            Map<Item, Fuel> t = new LinkedHashMap<>();
            t.put(Items.COAL, new Fuel(0, 0.08f, 0.25f));
            t.put(Items.CHARCOAL, new Fuel(0, 0.03f, 0.30f));
            t.put(Pyro.FIRELOG.get(), new Fuel(1200, 0.12f, 0.20f));
            t.put(Pyro.PITCH_BRAND.get(), new Fuel(600, 0.30f, 0.05f));
            t.put(Pyro.COAL_BRICK.get(), new Fuel(4000, 0.20f, 0.35f));
            t.put(Pyro.FUEL_PELLET.get(), new Fuel(400, 0.04f, 0.35f));
            table = t;
        }
        return table;
    }

    /** The fuel row of {@code item}, or null when it is not listed (use the defaults). */
    public static Fuel listed(Item item) {
        return table().get(item);
    }

    /** Every listed fuel, in table order (for the JEI pages). */
    public static Map<Item, Fuel> all() {
        return table();
    }

    /** Burn ticks of one item: the listed value, else its furnace fuel time. */
    public static int burnTime(ItemStack stack) {
        Fuel fuel = listed(stack.getItem());
        if (fuel != null && fuel.burn() > 0)
            return fuel.burn();
        return stack.getBurnTime(RecipeType.SMELTING);
    }

    public static float sootRate(ItemStack stack) {
        Fuel fuel = listed(stack.getItem());
        return fuel == null ? DEFAULT_SOOT : fuel.soot();
    }

    public static float ashRate(ItemStack stack) {
        Fuel fuel = listed(stack.getItem());
        return fuel == null ? DEFAULT_ASH : fuel.ash();
    }

    /** Expected soot / ash items for burning {@code ticks} of this fuel (a fraction: the caller carries it). */
    public static float sootFor(ItemStack stack, int ticks) {
        return sootRate(stack) * ticks / 1000f;
    }

    public static float ashFor(ItemStack stack, int ticks) {
        return ashRate(stack) * ticks / 1000f;
    }
}
