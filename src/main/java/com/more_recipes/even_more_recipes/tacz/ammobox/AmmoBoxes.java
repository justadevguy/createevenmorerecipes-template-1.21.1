package com.more_recipes.even_more_recipes.tacz.ammobox;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The tiered ammo boxes and Ammo Crate perks. Boxes are lines of tools/tables/ammo_boxes_table.py. */
public final class AmmoBoxes {

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);
    private static final List<DeferredItem<AmmoBoxItem>> BOXES = new ArrayList<>();

    static final DeferredHolder<RecipeSerializer<?>, AmmoBoxUpgradeRecipe.Serializer> UPGRADE =
        SERIALIZERS.register("ammo_box_upgrade", AmmoBoxUpgradeRecipe.Serializer::new);

    private AmmoBoxes() {}

    static void box(String id, AmmoBoxSpec spec, boolean fireproof) {
        BOXES.add(CreateEvenMoreRecipes.ITEMS.registerItem(id, properties -> new AmmoBoxItem(spec, fireproof ? properties.fireResistant() : properties)));
    }

    public static void init(IEventBus modEventBus) {
        GeneratedAmmoBoxes.init();
        SERIALIZERS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(AmmoBoxes::onPickup);
    }

    public static List<ItemStack> tabItems() {
        return BOXES.stream().map(box -> new ItemStack(box.get())).toList();
    }

    /** Ammo on the ground goes straight into a carried box that already holds that caliber and has the pickup perk. */
    private static void onPickup(ItemEntityPickupEvent.Pre event) {
        ItemEntity entity = event.getItemEntity();
        ItemStack ground = entity.getItem();
        IAmmo ammo = IAmmo.getIAmmoOrNull(ground);
        if (ammo == null || entity.level().isClientSide || entity.hasPickUpDelay()
            || entity.getTarget() != null && !entity.getTarget().equals(event.getPlayer().getUUID()))
            return;
        ResourceLocation id = ammo.getAmmoId(ground);
        Inventory inventory = event.getPlayer().getInventory();
        ItemStack rest = ground.copy();
        for (int slot = 0; slot < inventory.getContainerSize() && !rest.isEmpty(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof AmmoBoxItem box && box.spec().pickup() && box.holds(stack, id))
                rest.shrink(box.insert(stack, id, rest.getCount(), false));
        }
        if (rest.getCount() == ground.getCount())
            return;
        event.getPlayer().playSound(SoundEvents.ITEM_PICKUP, 0.4f, 1.4f);
        if (rest.isEmpty()) {
            entity.discard();
            event.setCanPickup(TriState.FALSE);
        } else
            entity.setItem(rest);
    }

    /** True if the shooter carries a fast-reload box holding ammo for this gun. */
    public static boolean reloadsFast(LivingEntity shooter, ItemStack gun) {
        if (!(shooter instanceof Player player) || gun == null)
            return false;
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null)
            return false;
        Inventory inventory = player.getInventory();
        ResourceLocation ammoId = null;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!(stack.getItem() instanceof AmmoBoxItem box) || !box.spec().fastReload())
                continue;
            if (ammoId == null) {
                ammoId = TimelessAPI.getCommonGunIndex(iGun.getGunId(gun))
                    .map(index -> index.getGunData().getAmmoId()).orElse(DefaultAssets.EMPTY_AMMO_ID);
            }
            if (box.holds(stack, ammoId))
                return true;
        }
        return false;
    }
}
