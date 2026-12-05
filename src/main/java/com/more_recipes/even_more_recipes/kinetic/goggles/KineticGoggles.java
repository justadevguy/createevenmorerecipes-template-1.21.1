package com.more_recipes.even_more_recipes.kinetic.goggles;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import com.simibubi.create.content.equipment.goggles.GogglesItem;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Kinetic tier: the Kinetic Goggles, a head-slot wearable that counts as Create's Engineer's Goggles and draws a
 * power graph of the network you look at (see {@link NetworkWatch} and {@link GogglesPackets}). Loading this class
 * adds the item to our register.
 */
public final class KineticGoggles {

    /** A {@link GogglesItem} subclass: the same equipping, dispensing and use behaviour as Create's. */
    public static final DeferredItem<GogglesItem> ITEM = ITEMS.registerItem("kinetic_goggles", GogglesItem::new,
        new Item.Properties().stacksTo(1));

    private KineticGoggles() {}

    /** Called from KineticTier.register: payloads and the server-side sampling. */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(GogglesPackets::register);
        NeoForge.EVENT_BUS.addListener(NetworkWatch::onLevelTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            NetworkWatch.clear();
            GogglesPackets.clear();
        });
    }

    /** Called inside commonSetup's enqueueWork: Create's goggle overlay counts the Kinetic Goggles as worn goggles. */
    public static void commonSetup() {
        GogglesItem.addIsWearingPredicate(KineticGoggles::isWearing);
    }

    public static boolean isWearing(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ITEM.get());
    }
}
