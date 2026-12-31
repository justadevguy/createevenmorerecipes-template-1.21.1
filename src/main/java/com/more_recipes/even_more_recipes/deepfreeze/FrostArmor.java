package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.EnumMap;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Frost Armor: four Cryosteel pieces lined with Cryo Insulation. Every piece is in {@code minecraft:freeze_immune_wearables},
 * so powder snow and cold biomes never freeze the wearer; the full set also shrugs off our own cold ({@link FreezeBurst}).
 * Defence is about diamond level (3 / 6 / 8 / 3, toughness 2.5, knockback resistance 0.05, durability factor 35).
 */
public final class FrostArmor {

    private static final DeferredRegister<ArmorMaterial> MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    public static final int DURABILITY_FACTOR = 35;

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MATERIAL = MATERIALS.register("frost",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 3);
                map.put(ArmorItem.Type.LEGGINGS, 6);
                map.put(ArmorItem.Type.CHESTPLATE, 8);
                map.put(ArmorItem.Type.HELMET, 3);
                map.put(ArmorItem.Type.BODY, 11);
            }),
            14,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/plates/cryosteel"))),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "frost"))),
            2.5F,
            0.05F));

    public static final DeferredItem<ArmorItem> HELMET = piece("frost_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> CHESTPLATE = piece("frost_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> LEGGINGS = piece("frost_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> BOOTS = piece("frost_boots", ArmorItem.Type.BOOTS);

    private FrostArmor() {}

    private static DeferredItem<ArmorItem> piece(String id, ArmorItem.Type type) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            p -> new ArmorItem(MATERIAL, type, p.durability(type.getDurability(DURABILITY_FACTOR))), new Item.Properties());
    }

    public static void register(IEventBus modEventBus) {
        MATERIALS.register(modEventBus);
    }

    public static void init() {}

    public static List<DeferredItem<ArmorItem>> pieces() {
        return List.of(HELMET, CHESTPLATE, LEGGINGS, BOOTS);
    }

    /** All four slots hold a Frost Armor piece. */
    public static boolean fullSet(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(HELMET.get()) && e.getItemBySlot(EquipmentSlot.CHEST).is(CHESTPLATE.get())
            && e.getItemBySlot(EquipmentSlot.LEGS).is(LEGGINGS.get()) && e.getItemBySlot(EquipmentSlot.FEET).is(BOOTS.get());
    }
}
