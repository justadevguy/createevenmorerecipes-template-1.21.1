package com.more_recipes.even_more_recipes.gear;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.crafting.Ingredient;

/** An armour set: the numbers of its material, what each piece keeps off, and what the whole set does. */
public final class ArmorSetSpec {

    /** Takes off {@code share} of the damage of a type ("ns:id" or "#ns:tag") with the full set on, a quarter of it for each piece. */
    record Resist(String damage, float share) {
        boolean matches(DamageSource source) {
            return damage.startsWith("#") ? source.is(TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(damage.substring(1))))
                : source.is(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse(damage)));
        }
    }

    final int[] points;
    final int durability;
    final String repair;
    float toughness;
    float knockback;
    int enchant = 10;
    final List<Resist> resists = new ArrayList<>();
    final Set<ResourceLocation> blocks = new HashSet<>();
    final List<GearAction> actions = new ArrayList<>();

    private ArmorSetSpec(int[] points, int durability, String repair) {
        this.points = points;
        this.durability = durability;
        this.repair = repair;
    }

    /** Armour points of the four pieces; durability factor (iron 15, diamond 33); repair item or "#tag". */
    public static ArmorSetSpec of(int helmet, int chestplate, int leggings, int boots, int durability, String repair) {
        return new ArmorSetSpec(new int[] {helmet, chestplate, leggings, boots}, durability, repair);
    }

    public ArmorSetSpec tough(float toughness, float knockback) {
        this.toughness = toughness;
        this.knockback = knockback;
        return this;
    }

    public ArmorSetSpec enchant(int value) {
        enchant = value;
        return this;
    }

    public ArmorSetSpec resists(String damage, float share) {
        resists.add(new Resist(damage, share));
        return this;
    }

    /** With the full set on, this effect cannot take hold. */
    public ArmorSetSpec blocks(String effect) {
        blocks.add(ResourceLocation.parse(effect));
        return this;
    }

    /** With the full set on, once a second on the wearer. */
    public ArmorSetSpec does(GearAction action) {
        actions.add(action);
        return this;
    }

    Ingredient repairWith() {
        return repair.startsWith("#") ? Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(repair.substring(1))))
            : Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(repair)));
    }
}
