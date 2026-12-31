package com.more_recipes.even_more_recipes.culinary.eating;

import net.minecraft.world.food.FoodProperties;

/**
 * How filling a food is, by its nutrition: a Snack (up to 3), a Meal (4 to 9) or a Feast (10 and more). The tier sets how long
 * the Well Fed bonus lasts and whether a Feast adds a level ({@link WellFed}).
 */
public enum FoodTier {
    SNACK("snack", 1200, 0),
    MEAL("meal", 6000, 0),
    FEAST("feast", 12000, 1);

    public static final int MEAL_NUTRITION = 4;
    public static final int FEAST_NUTRITION = 10;

    private final String id;
    private final int ticks;
    private final int bonusLevels;

    FoodTier(String id, int ticks, int bonusLevels) {
        this.id = id;
        this.ticks = ticks;
        this.bonusLevels = bonusLevels;
    }

    public String id() {
        return id;
    }

    /** How long the Well Fed effect this food gives lasts, in ticks. */
    public int ticks() {
        return ticks;
    }

    /** Levels this tier adds on top of the variety bonus. */
    public int bonusLevels() {
        return bonusLevels;
    }

    public String langKey() {
        return "createevenmorerecipes.food_tier." + id;
    }

    public static FoodTier of(FoodProperties food) {
        if (food.nutrition() >= FEAST_NUTRITION)
            return FEAST;
        return food.nutrition() >= MEAL_NUTRITION ? MEAL : SNACK;
    }
}
