package com.more_recipes.even_more_recipes.fluids2.drinks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of the drink items of Fluid Expansion II (X1b): one bottled (or mugged) item per drinkable fluid, the empty Mug,
 * and the table of what each drink does. {@code tools/fluids2/fe2_drinks.py} keeps the same fluid to item table for the
 * generators (it checks every id against this file). Drinks are hand-kept data: add a row to {@link #DRINK_LIST}, to the
 * Python table, and to the {@code drinks} fluid tag (X0).
 */
public final class Fluids2Drinks {

    /** The fluids a Beverage Tap can pour (source and flowing, X0). */
    public static final TagKey<Fluid> DRINKS = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "drinks"));

    /** What a Beverage Tap takes per bottle or mug. */
    public static final int SERVING = 250;

    /** One potion effect of a drink. */
    public record Effect(Holder<MobEffect> effect, int seconds, int amplifier) {}

    /**
     * A drink: its fluid id (path, {@code createevenmorerecipes:}), item id, whether it comes in a Mug (else a Glass Bottle),
     * whether it is alcoholic (counts for the nausea rule), the food values, its effects and the special cleansing flags.
     */
    public record Drink(String fluid, String item, boolean mug, boolean alcoholic, int nutrition, float saturation,
                        List<Effect> effects, boolean clearsAll, boolean clearsNausea) {

        public Item container() {
            return mug ? MUG.get() : Items.GLASS_BOTTLE;
        }
    }

    public static final DeferredItem<Item> MUG = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("mug");

    private static final List<Drink> DRINK_LIST = new ArrayList<>();
    private static final Map<String, Drink> BY_FLUID = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<FluidDrinkItem>> ITEMS = new LinkedHashMap<>();

    static {
        // fluid, item, mug, alcoholic, nutrition, saturation modifier, effects
        add("beer", "beer_bottle", false, true, 2, 0.4f, e(MobEffects.DAMAGE_RESISTANCE, 60, 0), e(MobEffects.CONFUSION, 5, 0));
        add("ale", "ale_bottle", false, true, 2, 0.4f, e(MobEffects.DAMAGE_BOOST, 45, 0), e(MobEffects.CONFUSION, 5, 0));
        add("stout", "stout_bottle", false, true, 2, 0.4f, e(MobEffects.DAMAGE_RESISTANCE, 30, 1),
            e(MobEffects.MOVEMENT_SLOWDOWN, 20, 0));
        add("berry_wine", "berry_wine_bottle", false, true, 2, 0.4f, e(MobEffects.REGENERATION, 15, 0),
            e(MobEffects.CONFUSION, 4, 0));
        add("glow_wine", "glow_wine_bottle", false, true, 2, 0.4f, e(MobEffects.NIGHT_VISION, 120, 0),
            e(MobEffects.GLOWING, 20, 0));
        add("dandelion_wine", "dandelion_wine_bottle", false, true, 2, 0.4f, e(MobEffects.LUCK, 90, 0));
        add("whiskey", "whiskey_bottle", false, true, 2, 0.4f, e(MobEffects.FIRE_RESISTANCE, 90, 0),
            e(MobEffects.DAMAGE_RESISTANCE, 30, 0), e(MobEffects.CONFUSION, 8, 0));
        add("rum", "rum_bottle", false, true, 2, 0.4f, e(MobEffects.WATER_BREATHING, 120, 0), e(MobEffects.MOVEMENT_SPEED, 20, 0));
        add("vodka", "vodka_bottle", false, true, 2, 0.4f, true, false, e(MobEffects.CONFUSION, 6, 0));
        add("apple_juice", "apple_juice_bottle", false, false, 2, 0.4f, e(MobEffects.ABSORPTION, 60, 1));
        add("carrot_juice", "carrot_juice_bottle", false, false, 2, 0.4f, e(MobEffects.NIGHT_VISION, 90, 0));
        add("berry_juice", "berry_juice_bottle", false, false, 2, 0.4f, e(MobEffects.MOVEMENT_SPEED, 60, 0));
        add("melon_juice", "melon_juice_bottle", false, false, 2, 0.4f, e(MobEffects.REGENERATION, 10, 0));
        add("glow_berry_juice", "glow_berry_juice_bottle", false, false, 2, 0.4f, e(MobEffects.GLOWING, 30, 0),
            e(MobEffects.NIGHT_VISION, 30, 0));
        add("soda_pop", "soda_pop_bottle", false, false, 2, 0.4f, e(MobEffects.MOVEMENT_SPEED, 20, 1), e(MobEffects.JUMP, 20, 0));
        add("sparkling_water", "sparkling_water_bottle", false, false, 2, 0.4f, false, true);
        add("mineral_water", "mineral_water_bottle", false, false, 2, 0.4f, e(MobEffects.ABSORPTION, 120, 0));
        add("coffee", "mug_of_coffee", true, false, 2, 0.4f, e(MobEffects.MOVEMENT_SPEED, 120, 0), e(MobEffects.DIG_SPEED, 120, 0));
        add("broth", "mug_of_broth", true, false, 6, 0.4f, e(MobEffects.REGENERATION, 6, 0));
        for (Drink drink : DRINK_LIST)
            registerItem(drink);
    }

    private Fluids2Drinks() {}

    private static Effect e(Holder<MobEffect> effect, int seconds, int amplifier) {
        return new Effect(effect, seconds, amplifier);
    }

    /** An effect of a drink, for the drinks other systems add through {@link #register}. */
    public static Effect effect(Holder<MobEffect> effect, int seconds, int amplifier) {
        return new Effect(effect, seconds, amplifier);
    }

    /**
     * Adds a drink from another system (the Culinary update's, generated in {@code CulinaryDrinkTable}) and registers its item.
     * Call it while the mod is constructing, before the item registry freezes.
     */
    public static void register(String fluid, String item, boolean mug, boolean alcoholic, int nutrition, float saturation,
                                boolean clearsAll, boolean clearsNausea, Effect... effects) {
        add(fluid, item, mug, alcoholic, nutrition, saturation, clearsAll, clearsNausea, effects);
        registerItem(BY_FLUID.get(fluid));
    }

    private static void registerItem(Drink drink) {
        ITEMS.put(drink.item(), CreateEvenMoreRecipes.ITEMS.registerItem(drink.item(),
            props -> new FluidDrinkItem(props.food(new FoodProperties.Builder().nutrition(drink.nutrition())
                .saturationModifier(drink.saturation()).alwaysEdible().build()).stacksTo(16), drink)));
    }

    private static void add(String fluid, String item, boolean mug, boolean alcoholic, int nutrition, float saturation,
                            Effect... effects) {
        add(fluid, item, mug, alcoholic, nutrition, saturation, false, false, effects);
    }

    private static void add(String fluid, String item, boolean mug, boolean alcoholic, int nutrition, float saturation,
                            boolean clearsAll, boolean clearsNausea, Effect... effects) {
        Drink drink = new Drink(fluid, item, mug, alcoholic, nutrition, saturation, List.of(effects), clearsAll, clearsNausea);
        DRINK_LIST.add(drink);
        BY_FLUID.put(fluid, drink);
    }

    /** Loading the class registers the items above. */
    public static void init() {}

    public static List<Drink> drinks() {
        return List.copyOf(DRINK_LIST);
    }

    /** The drink a fluid (source or flowing) makes, or null. */
    public static @Nullable Drink byFluid(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (!CreateEvenMoreRecipes.MODID.equals(id.getNamespace()))
            return null;
        String path = id.getPath();
        return BY_FLUID.get(path.startsWith("flowing_") ? path.substring("flowing_".length()) : path);
    }

    /** The drink item of a fluid, or null. */
    public static @Nullable Item itemFor(Fluid fluid) {
        Drink drink = byFluid(fluid);
        return drink == null ? null : ITEMS.get(drink.item()).get();
    }

    /**
     * What a Beverage Tap does: draws one {@link #SERVING} of a drink whose container is the given item (Glass Bottle or
     * Mug) from the handler and returns the filled drink, or an empty stack if no tank holds a matching drink.
     */
    public static ItemStack pour(IFluidHandler handler, ItemStack container) {
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack fluid = handler.getFluidInTank(tank);
            if (fluid.isEmpty() || !fluid.getFluid().is(DRINKS))
                continue;
            Drink drink = byFluid(fluid.getFluid());
            if (drink == null || !container.is(drink.container()))
                continue;
            FluidStack wanted = fluid.copyWithAmount(SERVING);
            FluidStack drawn = handler.drain(wanted, IFluidHandler.FluidAction.SIMULATE);
            if (drawn.getAmount() < SERVING)
                continue;
            handler.drain(wanted, IFluidHandler.FluidAction.EXECUTE);
            return new ItemStack(ITEMS.get(drink.item()).get());
        }
        return ItemStack.EMPTY;
    }
}
