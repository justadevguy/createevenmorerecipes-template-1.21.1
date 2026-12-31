package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The six food groups of the Balanced Diet (Culinary II chat 5). Each is an item tag {@code createevenmorerecipes:food_group/<id>}
 * written by {@code tools/culinary2/gen_culinary2_dining.py}: vanilla and modded foods are listed by hand, every dish of this mod gets the
 * groups of what it is made from (at most three). A food can be in several groups; a food in none is neutral.
 */
public enum FoodGroup {
    FRUIT("fruit", 0xE8506A),
    VEGETABLE("vegetable", 0x5CB84A),
    GRAIN("grain", 0xE0B050),
    PROTEIN("protein", 0xC4603C),
    DAIRY("dairy", 0xF2E8C0),
    SWEETS("sweets", 0xB070D8);

    private final String id;
    private final int colour;
    private final TagKey<Item> tag;

    FoodGroup(String id, int colour) {
        this.id = id;
        this.colour = colour;
        this.tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "food_group/" + id));
    }

    public String id() {
        return id;
    }

    /** The colour of the group's pip in the HUD and the tooltip. */
    public int colour() {
        return colour;
    }

    public TagKey<Item> tag() {
        return tag;
    }

    public String langKey() {
        return "createevenmorerecipes.food_group." + id;
    }

    /** The groups one food belongs to. */
    public static Set<FoodGroup> of(ItemStack stack) {
        Set<FoodGroup> groups = EnumSet.noneOf(FoodGroup.class);
        for (FoodGroup group : values())
            if (stack.is(group.tag))
                groups.add(group);
        return groups;
    }

    /** The groups present among foods (item ids, as in the player's recent-foods list). */
    public static Set<FoodGroup> of(List<ResourceLocation> foods) {
        Set<FoodGroup> groups = EnumSet.noneOf(FoodGroup.class);
        for (ResourceLocation id : foods)
            groups.addAll(of(new ItemStack(BuiltInRegistries.ITEM.get(id))));
        return groups;
    }
}
