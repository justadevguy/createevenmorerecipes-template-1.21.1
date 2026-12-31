package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.EnumMap;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Fire Suit: four Hardened Leather pieces with a wool lining (leather-like defence 1 / 3 / 2 / 1, durability factor 15, the items
 * do not burn). Each piece worn cuts damage of the {@code minecraft:is_fire} types (fire, lava, burning, magma) by
 * {@link #PIECE_CUT}; the full set also lets you burn for at most {@link #FULL_SET_BURN_TICKS} ticks (checked every 10 ticks).
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class FireSuit {

    public static final float PIECE_CUT = 0.2f;
    public static final int FULL_SET_BURN_TICKS = 20;
    public static final int DURABILITY_FACTOR = 15;

    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MATERIAL = MATERIALS.register("fire_suit",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 1);
                map.put(ArmorItem.Type.LEGGINGS, 2);
                map.put(ArmorItem.Type.CHESTPLATE, 3);
                map.put(ArmorItem.Type.HELMET, 1);
                map.put(ArmorItem.Type.BODY, 3);
            }),
            12,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(com.more_recipes.even_more_recipes.frontier2.textile.Textile.HARDENED_LEATHER.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fire_suit"))),
            0f,
            0f));

    public static final DeferredItem<ArmorItem> HOOD = piece("fire_suit_hood", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> JACKET = piece("fire_suit_jacket", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> TROUSERS = piece("fire_suit_trousers", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> BOOTS = piece("fire_suit_boots", ArmorItem.Type.BOOTS);

    private FireSuit() {}

    private static DeferredItem<ArmorItem> piece(String id, ArmorItem.Type type) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            p -> new ArmorItem(MATERIAL, type, p.durability(type.getDurability(DURABILITY_FACTOR)).fireResistant()), new Item.Properties());
    }

    public static void register(IEventBus modEventBus) {
        MATERIALS.register(modEventBus);
    }

    public static List<DeferredItem<ArmorItem>> pieces() {
        return List.of(HOOD, JACKET, TROUSERS, BOOTS);
    }

    /** How many Fire Suit pieces {@code e} wears (0-4). */
    public static int worn(LivingEntity e) {
        int n = 0;
        if (e.getItemBySlot(EquipmentSlot.HEAD).is(HOOD.get()))
            n++;
        if (e.getItemBySlot(EquipmentSlot.CHEST).is(JACKET.get()))
            n++;
        if (e.getItemBySlot(EquipmentSlot.LEGS).is(TROUSERS.get()))
            n++;
        if (e.getItemBySlot(EquipmentSlot.FEET).is(BOOTS.get()))
            n++;
        return n;
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypeTags.IS_FIRE))
            return;
        int n = worn(event.getEntity());
        if (n > 0)
            event.setAmount(event.getAmount() * (1f - PIECE_CUT * n));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 10 != 0 || player.getRemainingFireTicks() <= FULL_SET_BURN_TICKS)
            return;
        if (worn(player) == 4)
            player.setRemainingFireTicks(FULL_SET_BURN_TICKS);
    }
}
